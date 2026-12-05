package ar.edu.utn.frba.ddsi.Services.impl;

import ar.edu.utn.frba.ddsi.DTOs.HojaDeRutaDTO;
import ar.edu.utn.frba.ddsi.DTOs.ParadaHojaDeRutaDTO;
import ar.edu.utn.frba.ddsi.Exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.Repositories.CamionRepository;
import ar.edu.utn.frba.ddsi.Repositories.EntregaRepository;
import ar.edu.utn.frba.ddsi.Repositories.RutaRepository;
import ar.edu.utn.frba.ddsi.Services.ChoferService;
import ar.edu.utn.frba.ddsi.models.entities.Camion;
import ar.edu.utn.frba.ddsi.models.entities.Entrega.Entrega;
import ar.edu.utn.frba.ddsi.models.entities.Ruta.Parada;
import ar.edu.utn.frba.ddsi.models.entities.Ruta.Posicion;
import ar.edu.utn.frba.ddsi.models.entities.Ruta.Ruta;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ChoferServiceImpl implements ChoferService {
    private final CamionRepository camionRepository;
    private final RutaRepository rutaRepository;
    private final EntregaRepository entregaRepository;
    private final Posicion deposito;

    public ChoferServiceImpl(CamionRepository camionRepository,
                             RutaRepository rutaRepository,
                             EntregaRepository entregaRepository,
                             @Value("${deposito_latitud}") Double depositoLatitud,
                             @Value("${deposito_longitud}") Double depositoLongitud) {
        this.camionRepository = camionRepository;
        this.rutaRepository = rutaRepository;
        this.entregaRepository = entregaRepository;
        this.deposito = new Posicion(depositoLatitud, depositoLongitud);
    }

    @Override
    public HojaDeRutaDTO hojaDeRuta(Long idChofer) {
        Camion camion = camionRepository.findByIdChofer(idChofer);
        if (camion == null) {
            throw new ResourceNotFoundException("El chofer " + idChofer + " no tiene un camión asignado");
        }
        Ruta ruta = rutaRepository.findActualPorPatente(camion.getPatente())
                .orElseThrow(() -> new ResourceNotFoundException("El camión " + camion.getPatente() + " no tiene una ruta planificada ni en curso"));
        Map<String, Entrega> entregas = entregaRepository.findByRutaId(ruta.getId()).stream()
                .collect(Collectors.toMap(Entrega::getId, Function.identity()));
        List<ParadaHojaDeRutaDTO> paradas = ruta.getParadas().stream()
                .sorted(Comparator.comparing(Parada::getNumero))
                .map(parada -> toDTO(parada, entregas.get(parada.getIdEntrega())))
                .toList();
        return new HojaDeRutaDTO(ruta.getId(), ruta.getPatenteCamion(), idChofer, ruta.getFecha(), ruta.getEstado(),
                ruta.getOrigen(), deposito, ruta.getDistanciaTotalKm(), ruta.getDuracionTotalMins(),
                ruta.getHoraInicioEstimada(), ruta.getHoraFinEstimada(), ruta.getPosicionActual(),
                ruta.getUltimaActualizacion(), paradas);
    }

    private ParadaHojaDeRutaDTO toDTO(Parada parada, Entrega entrega) {
        if (entrega == null) {
            return new ParadaHojaDeRutaDTO(parada.getNumero(), parada.getHoraLlegadaEstimada(), parada.getIdEntrega(),
                    parada.getCodigoEntrega(), null, null, null, null, null, null, null);
        }
        var entidad = entrega.getEntidadBeneficiaria();
        return new ParadaHojaDeRutaDTO(parada.getNumero(), parada.getHoraLlegadaEstimada(), entrega.getId(),
                entrega.getCodigo(), entrega.getEstadoEntrega(),
                entrega.getDonacion() == null ? null : entrega.getDonacion().getId(),
                entidad == null ? null : entidad.getId(),
                entidad == null ? null : entidad.getDireccion(),
                entidad == null ? null : entidad.getLatitud(),
                entidad == null ? null : entidad.getLongitud(),
                entrega.getMotivoNoEntrega());
    }
}