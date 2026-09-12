package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.*;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.DonacionesSegmentadasSegunDonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.DonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.BienService;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.DonacionSegmentadaService;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.DonacionService;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.DonanteService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@AllArgsConstructor
public class DonacionServiceImpl implements DonacionService {

    private final DonanteService donanteService;
    private final DonacionSegmentadaService donacionSegmentadaService;
    private final BienService bienService;

    private final DonacionRepository donacionRepository;
    private void validateRequest(DonacionRequest request) {

        if(request == null) throw new BusinessException("El body de la request no debe ser nulo");
        if(request.idDonante() == null) throw new BusinessException("El idDonante de la Donacion no debe ser nulo");
        if(request.descripcion() == null || request.descripcion().isEmpty()) throw new BusinessException("La donacion debe tener una descripcion");
        if(request.bienes() == null || request.bienes().isEmpty()) throw  new BusinessException("La donacion debe contener al menos un bien");
    }
    @Override
    public DonacionResponse create(DonacionRequest request) {
        validateRequest(request);

        Donante donante = donanteService.getDonante(request.idDonante());
        List<Bien> bienes = bienService.getBienes(request.bienes());
        LocalDate fecha = LocalDate.now();

        Donacion donacion = new Donacion(null,
                donante,
                fecha,
                request.descripcion(),
                bienes);

        donacion = donacionRepository.save(donacion);

        return toResponse(donacion);
    }

    @Override
    public DonacionResponse update(Long idDonacion, DonacionRequest request) {
        validateRequest(request);
        Donacion donacion = this.getDonacion(idDonacion);
        donacion.setDescripcion(request.descripcion());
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
        DonacionResponse donacionResponse = this.findByID(donacionRequest.idDonacion());
        return donacionResponse == null ? create(donacionRequest) : donacionResponse;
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
        if(donacion == null) throw new ResourceNotFoundException("La Donación con idSolicitud " + idDonacion + " no se encuentra en el repositorio");
        return donacion;
    }

    @Override
    public Donacion getDonacion(DonacionRequest donacionRequest) {
        DonacionResponse donacionResponse = this.findOrCreate(donacionRequest);
        Donante donante = donanteService.getDonante(donacionResponse.idDonante());
        List<Bien> bienes = donacionResponse.bienes().stream().map(bienResponse -> bienService.getBien(bienResponse.idBien())).toList();
        Donacion donacion = new Donacion(
                donacionResponse.idDonacion(),
                donante,
                donacionResponse.fechaRegistro(),
                donacionResponse.descripcion(),
                bienes
        );
        return donacion;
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
                bienService.toResponse(donacion.getBienes())
        );
    }
}
