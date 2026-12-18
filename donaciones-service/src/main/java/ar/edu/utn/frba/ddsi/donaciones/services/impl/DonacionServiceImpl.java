package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.*;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.asignaciones.PropuestaAsignacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.asignaciones.PropuestaCruce;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.asignaciones.PropuestasDashboardResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.DonacionesSegmentadasSegunDonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.ItemDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.PropuestaAsignacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.TipoEstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.algoritmos.AlgoritmoMatchmaking;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.DonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.DonacionSegmentadaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.NecesidadRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.PropuestaAsignacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.BienService;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.DonacionSegmentadaService;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.DonacionService;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.DonanteService;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.ItemDonacionService;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.NotificacionAsignacionService;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import ar.edu.utn.frba.ddsi.donaciones.dto.logistica.DonacionAsignadaEvent;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import org.springframework.context.ApplicationEventPublisher;

@Service
public class DonacionServiceImpl implements DonacionService {

    private final DonanteService donanteService;
    private final DonacionSegmentadaService donacionSegmentadaService;
    private final ItemDonacionService itemDonacionService;
    private final DonacionRepository donacionRepository;
    private final DonacionSegmentadaRepository donacionSegmentadaRepository;
    private final NecesidadRepository necesidadRepository;
    private final PropuestaAsignacionRepository propuestaAsignacionRepository;
    private final List<AlgoritmoMatchmaking> algoritmosMatchmaking;
    private final NotificacionAsignacionService notificacionAsignacionService;
    private final ApplicationEventPublisher eventPublisher;

    public DonacionServiceImpl(
        @Lazy DonanteService donanteService,
        @Lazy DonacionSegmentadaService donacionSegmentadaService,
        @Lazy BienService bienService,
        ItemDonacionService itemDonacionService,
        DonacionRepository donacionRepository,
        DonacionSegmentadaRepository donacionSegmentadaRepository,
        NecesidadRepository necesidadRepository,
        PropuestaAsignacionRepository propuestaAsignacionRepository,
        List<AlgoritmoMatchmaking> algoritmosMatchmaking,
        NotificacionAsignacionService notificacionAsignacionService,
        ApplicationEventPublisher eventPublisher
    ) {
        this.donanteService = donanteService;
        this.donacionSegmentadaService = donacionSegmentadaService;
        this.itemDonacionService = itemDonacionService;
        this.donacionRepository = donacionRepository;
        this.donacionSegmentadaRepository = donacionSegmentadaRepository;
        this.necesidadRepository = necesidadRepository;
        this.propuestaAsignacionRepository = propuestaAsignacionRepository;
        this.algoritmosMatchmaking = algoritmosMatchmaking;
        this.eventPublisher = eventPublisher;
        this.notificacionAsignacionService = notificacionAsignacionService;
    }

    private void validateRequest(DonacionRequest request) {
        if (request == null) throw new BusinessException("El body de la request no debe ser nulo");
        if (request.idDonante() == null) throw new BusinessException("El idDonante de la Donacion no debe ser nulo");
        if (request.descripcion() == null || request.descripcion().isEmpty())
            throw new BusinessException("La donacion debe tener una descripcion");
        if (request.itemsADonar() == null || request.itemsADonar().isEmpty())
            throw new BusinessException("La donacion debe contener al menos un ItemDonacion");
        boolean faltanMedidas = request.itemsADonar().stream()
            .anyMatch(item -> item != null && item.idItemDonacion() == null && !item.tieneBultoCompleto());
        if (faltanMedidas)
            throw new BusinessException("Cada bien tiene que tener el peso y las medidas del bulto (alto, ancho y profundidad) mayores a cero");
    }

    @Override
    public DonacionResponse create(DonacionRequest request) {
        validateRequest(request);

        Donante donante = donanteService.getDonante(request.idDonante());
        List<ItemDonacion> items = request.itemsADonar().stream()
            .map(itemDonacionService::getOrCreate)
            .toList();

        LocalDate fecha = LocalDate.now();

        Donacion donacion = new Donacion(null,
            donante,
            fecha,
            request.descripcion(),
            items);

        donacion = donacionRepository.save(donacion);

        donacionSegmentadaService.segmentarDonacionAsync(donacion.getId());

        return toResponse(donacion);
    }

    @Override
    public DonacionResponse update(Long idDonacion, DonacionRequest request) {
        validateRequest(request);
        Donacion donacion = this.getDonacion(idDonacion);
        donacion.setDescripcion(request.descripcion());
        if (request.itemsADonar() != null && !request.itemsADonar().isEmpty()) {
            List<ItemDonacion> items = request.itemsADonar().stream()
                .map(itemDonacionService::getOrCreate)
                .toList();
            donacion.setItemsADonar(items);
        }
        donacionRepository.save(donacion);
        return toResponse(donacion);
    }

    @Override
    public ColeccionDonacionesResponse findAll(LocalDate fechaInicio, LocalDate fechaFin) {
        List<DonacionResponse> donaciones = donacionRepository.findAll(fechaInicio, fechaFin)
            .stream()
            .map(this::toResponse)
            .toList();
        return new ColeccionDonacionesResponse(fechaInicio, fechaFin, donaciones);
    }

    @Override
    public DonacionResponse findByID(Long idDonacion) {
        Donacion donacion = this.getDonacion(idDonacion);
        return toResponse(donacion);
    }

    @Override
    public DonacionResponse findOrCreate(DonacionRequest donacionRequest) {
        if (donacionRequest == null) return null;
        if (donacionRequest.idDonacion() == null) {
            return create(donacionRequest);
        }
        Donacion donacion = donacionRepository.findByID(donacionRequest.idDonacion());
        return donacion != null ? toResponse(donacion) : create(donacionRequest);
    }

    @Override
    public DonacionesSegmentadasSegunDonacionResponse findDonacionesSegmentadas(Long idDonacion) {
        return donacionSegmentadaService.findByDonacion(idDonacion);
    }

    @Override
    public DonacionesSegunDonanteResponse findByDonante(Long idDonante, LocalDate fechaInicio, LocalDate fechaFin) {
        List<DonacionResponse> donaciones = donacionRepository.findByDonante(idDonante, fechaInicio, fechaFin).stream().map(this::toResponse).toList();
        return new DonacionesSegunDonanteResponse(
            idDonante,
            donaciones
        );
    }

    @Override
    public DonacionesSegunBienResponse findByBien(Long idBien, LocalDate fechaInicio, LocalDate fechaFin) {
        List<DonacionResponse> donaciones = donacionRepository.findByBien(idBien, fechaInicio, fechaFin).stream().map(this::toResponse).toList();
        return new DonacionesSegunBienResponse(
            idBien,
            fechaInicio,
            fechaFin,
            donaciones
        );
    }

    @Override
    public Donacion getDonacion(Long idDonacion) {
        Donacion donacion = donacionRepository.findByID(idDonacion);
        if (donacion == null)
            throw new ResourceNotFoundException("La Donación con id " + idDonacion + " no se encuentra en el repositorio");
        return donacion;
    }

    @Override
    public Donacion getDonacion(DonacionRequest donacionRequest) {
        DonacionResponse donacionResponse = this.findOrCreate(donacionRequest);
        return donacionRepository.findByID(donacionResponse.idDonacion());
    }

    @Override
    public void delete(Long idDonacion) {
        donacionSegmentadaService.deleteByDonacion(idDonacion);
        donacionRepository.delete(idDonacion);
    }

    @Override
    public void deleteByDonante(Long idDonante) {
        this.findByDonante(idDonante, null, null)
            .donaciones()
            .stream()
            .map(DonacionResponse::idDonacion)
            .forEach(this::delete);
    }

    @Override
    public DonacionResponse toResponse(Donacion donacion) {
        return new DonacionResponse(
            donacion.getId(),
            donacion.getDonante().getId(),
            donacion.getDescripcion(),
            donacion.getFechaRegistro(),
            itemDonacionService.toResponse(donacion.getItemsADonar()).items()
        );
    }
}

