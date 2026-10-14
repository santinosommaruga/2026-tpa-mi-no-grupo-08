package ar.edu.utn.frba.ddsi.services.impl;

import ar.edu.utn.frba.ddsi.clients.DonacionRemotaMapper;
import ar.edu.utn.frba.ddsi.clients.DonacionesClient;
import ar.edu.utn.frba.ddsi.clients.dto.DonacionesSegmentadasRemotasDTO;
import ar.edu.utn.frba.ddsi.exceptions.ConflictException;
import ar.edu.utn.frba.ddsi.models.entities.Categoria.Categoria;
import ar.edu.utn.frba.ddsi.models.entities.Categoria.EstadoCategoria;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.Categoria.SubcategoriaBien;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.Donacion;
import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
import ar.edu.utn.frba.ddsi.models.entities.Mision.EstadoMision;
import ar.edu.utn.frba.ddsi.models.entities.Mision.Mision;
import ar.edu.utn.frba.ddsi.repositories.DonacionRepository;
import ar.edu.utn.frba.ddsi.repositories.DonanteRepository;
import ar.edu.utn.frba.ddsi.services.DonacionService;
import ar.edu.utn.frba.ddsi.services.InsigniaService;
import ar.edu.utn.frba.ddsi.services.NotificacionIncentivosService;
import feign.FeignException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DonacionServiceImpl implements DonacionService {
    private static final Logger LOGGER = LoggerFactory.getLogger(DonacionServiceImpl.class);

    private final DonanteRepository donanteRepository;
    private final DonacionRepository donacionRepository;
    private final InsigniaService insigniaService;
    private final DonacionesClient donacionesClient;
    private final DonacionRemotaMapper donacionRemotaMapper;
    private final NotificacionIncentivosService notificacionIncentivosService;

    public DonacionServiceImpl(DonanteRepository donanteRepository, DonacionRepository donacionRepository, InsigniaService insigniaService, DonacionesClient donacionesClient, DonacionRemotaMapper donacionRemotaMapper, NotificacionIncentivosService notificacionIncentivosService){
        this.donanteRepository = donanteRepository;
        this.donacionRepository = donacionRepository;
        this.insigniaService = insigniaService;
        this.donacionesClient = donacionesClient;
        this.donacionRemotaMapper = donacionRemotaMapper;
        this.notificacionIncentivosService = notificacionIncentivosService;
    }

    @Override
    @Transactional
    public void chequearEstadoMisionYCategoria(Long id) {
        Donante donante = donanteRepository.findById(id);

        List<Donacion> donaciones;
        try {
            donaciones = traerDonaciones(id);
        } catch (FeignException e) {
            // Donaciones no disponible: no recalculamos ahora, se reintentará en el próximo evento
            LOGGER.warn("No se pudieron obtener las donaciones del donante {}: {}", id, e.getMessage());
            return;
        }
        // Se actualiza la copia local de las donaciones y se usan las instancias ya persistidas
        donante.setDonaciones(new ArrayList<>(donacionRepository.saveAll(donaciones)));

        Categoria categoriaActual = donante.getCategorias().stream()
                .filter(categoria -> categoria.getEstado() == EstadoCategoria.ACTUAL)
                .findFirst()
                .orElse(null);
        if (categoriaActual == null) {
            donanteRepository.save(donante);
            return;
        }

        Mision misionActual = categoriaActual.misionActual();
        if (misionActual == null) {
            throw new ConflictException("El donante " + id + " no tiene mision activa");
        }
        misionActual.iniciar();
        misionActual.chequearProgreso(donante);

        if (misionActual.getEstado() == EstadoMision.COMPLETADA) {
            Mision siguiente = categoriaActual.misionActual();
            if (siguiente != null) {
                siguiente.iniciar();
            }
            insigniaService.publicarInsignia(donante.getNombreUsuario(), misionActual.getInsignia());
            // Evento 4 - notificar mision completada
            notificacionIncentivosService.notificarMisionCompletada(id, misionActual);

            // Evento 5 - notificar cambio de categoria
            Categoria nuevaCategoria = categoriaActual.chequearCategoria(donante);
            if (nuevaCategoria != categoriaActual) {
                notificacionIncentivosService.notificarCambioCategoria(id, nuevaCategoria);
            }
        }

        donanteRepository.save(donante);
    }

    private List<Donacion> traerDonaciones(Long idDonante) {
        DonacionesSegmentadasRemotasDTO respuesta = donacionesClient.obtenerDonacionesPorDonante(idDonante);
        if (respuesta == null || respuesta.donacionesSegmentadas() == null) {
            return List.of();
        }
        Map<Long, SubcategoriaBien> subcategorias = new HashMap<>();
        return respuesta.donacionesSegmentadas().stream()
                .map(dto -> donacionRemotaMapper.aDominio(dto, subcategoria(dto.idSubcategoria(), subcategorias)))
                .toList();
    }

    private SubcategoriaBien subcategoria(Long idSubcategoria, Map<Long, SubcategoriaBien> cache) {
        if (idSubcategoria == null) {
            return null;
        }
        return cache.computeIfAbsent(idSubcategoria,
                idSub -> donacionRemotaMapper.subcategoriaADominio(donacionesClient.obtenerSubcategoria(idSub)));
    }
}
