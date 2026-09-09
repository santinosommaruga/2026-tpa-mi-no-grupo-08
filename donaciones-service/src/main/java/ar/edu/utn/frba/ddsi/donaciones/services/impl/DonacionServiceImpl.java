package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.asignaciones.PropuestaCruce;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.ItemDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.EstadoDonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.PropuestaAsignacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.algoritmos.AlgoritmoMatchmaking;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.DonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.DonacionSegmentadaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.DonanteRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.NecesidadRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.PropuestaAsignacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.DonacionService;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.DonanteService;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.ItemDonacionService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class DonacionServiceImpl implements DonacionService {
    private final DonacionRepository donacionRepository;
    private final DonanteRepository donanteRepository;
    private final PropuestaAsignacionRepository propuestaAsignacionRepository;
    private final NecesidadRepository necesidadRepository;
    private final DonacionSegmentadaRepository donacionSegmentadaRepository;

    private final DonanteService donanteService;
    private final ItemDonacionService itemDonacionService;

    private final List<AlgoritmoMatchmaking> algoritmosMatchmaking;

    @Override
    public DonacionResponse create(DonacionRequest request) {
        return null;
        /*
        //TODO: REVISAR
        validateRequest(request);
        Donante donanteDominio = this.getDonanteDominio(request.donante());
        Donacion donacion = new Donacion(donanteDominio.getId(), request.fecha(), request.descripcion());
        Donacion donacionPersistida = donacionRepository.save(donacion);
        this.saveItemsDonacion(request.items(), donacionPersistida, donanteDominio);
        return toResponse(donacionPersistida);*/
    }
    private Donante getDonanteDominio(DonanteRequest donanteRequest) {
        return null;
        /*
        //TODO: AHORA HAY UN SOLO DONANTE
        if (donanteRequest == null) throw new BusinessException("El donante de la donación no puede ser nulo");
        DonanteResponse donanteResponse = donanteService.create(donanteRequest);
        Long idDonante = switch (donanteResponse) {
            case DonanteHumanoResponse donanteHumanoResponse -> donanteHumanoResponse.id();
            case DonanteJuridicoResponse donanteJuridicoResponse -> donanteJuridicoResponse.id();
            default -> throw new BusinessException("Tipo de Donante Response desconocido");
        };
        return donanteRepository.findByID(idDonante);*/
    }
    private void saveItemsDonacion(List<ItemDonacionRequest> itemDonacionRequests, Donacion donacion, Donante donante) {
        itemDonacionRequests.forEach(itemDonacionRequest -> {
            itemDonacionRequest.setIdDonacion(donacion.getId());
            itemDonacionRequest.setIdDonante(donante.getId());
            itemDonacionService.create(itemDonacionRequest); // 👈 El servicio de item ya sabe crear o recuperar el Bien
        });
    }
    @Override
    public DonacionResponse update(Long idDonacion, DonacionRequest request) {
        return null;
        /*
        //TODO: REVISAR
        Donacion donacion = donacionRepository.findByID(idDonacion);
        Donante donanteDominio = this.getDonanteDominio(request.donante());
        donacion.setFecha(request.fecha());
        donacion.setDescripcion(request.descripcion());
        donacion.setIdDonante(donanteDominio.getId());
        Donacion donacionActualizada = donacionRepository.save(donacion);
        itemDonacionService.deleteByDonacionId(idDonacion);
        this.saveItemsDonacion(request.items(), donacionActualizada, donanteDominio);
        return toResponse(donacionActualizada);*/
    }
    public void validateRequest(DonacionRequest request) {
        /*
        //TODO: REVISAR
        if(request == null) throw new BusinessException("El body de la Donacion no debe ser nulo");
        if(request.donante() == null) throw new BusinessException("La Donacion debe tener un Donante");
        if(request.items() == null || request.items().isEmpty()) throw new BusinessException("La Donacion debe tener Items");*/
    }
    @Override
    public List<DonacionResponse> findAll() {
        return donacionRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public DonacionResponse findByID(Long idDonacion) {
        return toResponse(donacionRepository.findByID(idDonacion));
    }

    @Override
    public void delete(Long idDonacion) {
        donacionRepository.delete(idDonacion);
    }
    @Override
    public DonacionResponse toResponse(Donacion donacion) {
        return null;
        /*
        //TODO: REVISAR
        DonanteResponse donanteResponse = donanteService.toResponse(donanteRepository.findByID(donacion.getIdDonante()));
        return new DonacionResponse(
                donacion.getId(),
                donanteResponse,
                donacion.getFecha(),
                donacion.getDescripcion()
        );
        */
    }

    @Override
    @Transactional
    public void procesoMatchmaking(){
        List<DonacionSegmentada> donacionesPendientes = donacionSegmentadaRepository.findByEstado(EstadoDonacionSegmentada.EN_DEPOSITO);
        List<Necesidad> necesidadesActivas = necesidadRepository.findNecesidadesActivas();

        for (DonacionSegmentada donacion : donacionesPendientes) {
            List<List<PropuestaCruce>> rankingsPorAlgoritmo = new ArrayList<>();
            for (AlgoritmoMatchmaking algoritmo : this.algoritmosMatchmaking) {
                rankingsPorAlgoritmo.add(algoritmo.generarRanking(necesidadesActivas, donacion));
            }
            buscarCoincidenciasYPersistir(donacion, rankingsPorAlgoritmo);
        }
    }
    @Override
    @Transactional
    public void asignarDonacionDePropuesta(Long idPropuesta) {
        PropuestaAsignacion asignacion = propuestaAsignacionRepository.findById(idPropuesta);
        DonacionSegmentada donacion = asignacion.getDonacion();
        Necesidad necesidad = asignacion.getNecesidad();

        asignacion.marcarComoAsignada();
        donacion.marcarComoAsignada();
        necesidad.marcarComoCubierta();

        propuestaAsignacionRepository.save(asignacion);

    }

    private void buscarCoincidenciasYPersistir(
        DonacionSegmentada donacion,
        List<List<PropuestaCruce>> rankingsPorAlgoritmo
    ) {
        Set<Long> idsComunesATodos = calcularInterseccionIds(rankingsPorAlgoritmo);

        for (List<PropuestaCruce> propuestasDeAlgoritmo : rankingsPorAlgoritmo) {
            analizarYGuardarPropuestas(propuestasDeAlgoritmo, idsComunesATodos, donacion);
        }
    }

    private Set<Long> calcularInterseccionIds(List<List<PropuestaCruce>> rankingsPorAlgoritmo) {
        if (rankingsPorAlgoritmo.isEmpty()) {
            return Collections.emptySet();
        }

        // Inicializamos la intersección con los IDs del primer algoritmo
        Set<Long> interseccion = new HashSet<>(extraerIdsNecesidades(rankingsPorAlgoritmo.get(0)));

        // Retenemos únicamente los IDs que también existan en los rankings restantes
        for (int i = 1; i < rankingsPorAlgoritmo.size(); i++) {
            interseccion.retainAll(extraerIdsNecesidades(rankingsPorAlgoritmo.get(i)));
        }

        return interseccion;
    }

    private Set<Long> extraerIdsNecesidades(List<PropuestaCruce> propuestas) {
        return propuestas.stream()
            .map(propuesta -> propuesta.necesidad().getId())
            .collect(Collectors.toSet());
    }

    private void analizarYGuardarPropuestas(
        List<PropuestaCruce> propuestas,
        Set<Long> idsComunesATodos,
        DonacionSegmentada donacion
    ) {
        for (PropuestaCruce propuesta : propuestas) {
            boolean apareceEnTodos = idsComunesATodos.contains(propuesta.necesidad().getId());

            PropuestaAsignacion propuestaAPersistir = new PropuestaAsignacion(
                null,
                donacion,
                propuesta.necesidad(),
                propuesta.score(),
                propuesta.nombreAlgoritmo(),
                apareceEnTodos,
                false,
                LocalDate.now()
            );
            propuestaAsignacionRepository.save(propuestaAPersistir);
        }
    }
}
