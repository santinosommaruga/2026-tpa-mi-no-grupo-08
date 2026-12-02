package ar.edu.utn.frba.ddsi.services.impl;

import ar.edu.utn.frba.ddsi.clients.DonacionRemotaMapper;
import ar.edu.utn.frba.ddsi.clients.DonacionesClient;
import ar.edu.utn.frba.ddsi.clients.dto.DonacionesSegmentadasRemotasDTO;
import ar.edu.utn.frba.ddsi.exceptions.ConflictException;
import ar.edu.utn.frba.ddsi.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.exceptions.ServicioNoDisponibleException;
import ar.edu.utn.frba.ddsi.models.entities.Categoria.Categoria;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.Categoria.SubcategoriaBien;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.Donacion;
import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
import ar.edu.utn.frba.ddsi.models.entities.Mision.EstadoMision;
import ar.edu.utn.frba.ddsi.models.entities.Mision.Mision;
import ar.edu.utn.frba.ddsi.observabilidad.MetricasIncentivos;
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

    private final MetricasIncentivos metricas;

    public DonacionServiceImpl(DonanteRepository donanteRepository, DonacionRepository donacionRepository, InsigniaService insigniaService, DonacionesClient donacionesClient, DonacionRemotaMapper donacionRemotaMapper, NotificacionIncentivosService notificacionIncentivosService, MetricasIncentivos metricas){
        this.donanteRepository = donanteRepository;
        this.donacionRepository = donacionRepository;
        this.insigniaService = insigniaService;
        this.donacionesClient = donacionesClient;
        this.donacionRemotaMapper = donacionRemotaMapper;
        this.notificacionIncentivosService = notificacionIncentivosService;
        this.metricas = metricas;
    }

    @Override
    @Transactional
    public void chequearEstadoMisionYCategoria(Long id) {
        Donante donante = donanteRepository.findById(id);

        List<Donacion> donaciones;
        try {
            donaciones = traerDonaciones(id);
        } catch (FeignException.NotFound e) {
            // Donaciones respondió, pero no conoce al donante: reintentar no lo arregla
            throw new ResourceNotFoundException("Donaciones no encontró al donante " + id);
        } catch (FeignException e) {
            // Donaciones no disponible: no se recalcula ni se guarda nada (rollback). Si vino por RabbitMQ,
            // el mensaje vuelve a la cola y se reintenta hasta que donaciones responda; por HTTP es un 503
            LOGGER.warn("No se pudieron obtener las donaciones del donante {}: {}", id, e.getMessage());
            throw new ServicioNoDisponibleException("donaciones", e);
        }
        // Se actualiza la copia local de las donaciones y se usan las instancias ya persistidas
        donante.setDonaciones(new ArrayList<>(donacionRepository.saveAll(donaciones)));

        Categoria categoriaActual = donante.categoriaActual();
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
            String tipoMision = misionActual.getClass().getSimpleName();
            LOGGER.info("El donante {} completó la misión {}", id, tipoMision);
            metricas.misionCompletada(tipoMision);
            insigniaService.publicarInsignia(donante.getNombreUsuario(), misionActual.getInsignia());
            // Evento 4 - notificar mision completada
            notificacionIncentivosService.notificarMisionCompletada(id, misionActual);

            // Evento 5 - notificar cambio de categoria
            Categoria nuevaCategoria = categoriaActual.chequearCategoria(donante);
            if (nuevaCategoria != categoriaActual) {
                LOGGER.info("El donante {} subió a la categoría {}", id, nuevaCategoria.getTipoCategoria());
                metricas.ascensoDeCategoria(String.valueOf(nuevaCategoria.getTipoCategoria()));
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
