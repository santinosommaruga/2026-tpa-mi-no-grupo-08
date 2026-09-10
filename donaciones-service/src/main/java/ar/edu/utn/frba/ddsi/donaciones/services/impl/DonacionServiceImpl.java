package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionesSegunDonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.DonacionesSegmentadasSegunDonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.DonacionService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class DonacionServiceImpl implements DonacionService {
    /*private final DonacionRepository donacionRepository;
    private final DonanteRepository donanteRepository;

    private final DonanteService donanteService;
    private final DonacionSegmentadaService donacionSegmentadaService;*/

    @Override
    public DonacionResponse create(DonacionRequest request) {
        return null;
    }

    @Override
    public DonacionResponse update(Long idDonacion, DonacionRequest request) {
        return null;
    }

    @Override
    public List<DonacionResponse> findAll() {
        return List.of();
    }

    @Override
    public DonacionResponse findByID(Long idDonacion) {
        return null;
    }

    @Override
    public DonacionesSegmentadasSegunDonacionResponse findDonacionesSegmentadas(Long idDonacion) {
        return null;
    }

    @Override
    public DonacionesSegunDonanteResponse findByDonante(Long idDonante) {
        return null;
    }

    @Override
    public void delete(Long idDonacion) {

    }

    @Override
    public DonacionResponse toResponse(Donacion donacion) {
        return null;
    }
/*
    @Override
    public DonacionResponse create(DonacionRequest request) {
        return null;
        
        //TODO: REVISAR
        validateRequest(request);
        Donante donanteDominio = this.getDonanteDominio(request.donante());
        Donacion donacion = new Donacion(donanteDominio.getId(), request.fecha(), request.descripcion());
        Donacion donacionPersistida = donacionRepository.save(donacion);
        this.saveItemsDonacion(request.items(), donacionPersistida, donanteDominio);
        return toResponse(donacionPersistida);
    }
    private Donante getDonanteDominio(DonanteRequest donanteRequest) {
        return null;
        
        //TODO: AHORA HAY UN SOLO DONANTE
        if (donanteRequest == null) throw new BusinessException("El donante de la donación no puede ser nulo");
        DonanteResponse donanteResponse = donanteService.create(donanteRequest);
        Long idDonante = switch (donanteResponse) {
            case DonanteHumanoResponse donanteHumanoResponse -> donanteHumanoResponse.id();
            case DonanteJuridicoResponse donanteJuridicoResponse -> donanteJuridicoResponse.id();
            default -> throw new BusinessException("Tipo de Donante Response desconocido");
        };
        return donanteRepository.findByID(idDonante);
    }
    private void saveItemsDonacion(List<DonacionSegmentadaRequest> donacionSegmentadaRequests, Donacion donacion, Donante donante) {
        donacionSegmentadaRequests.forEach(donacionSegmentadaRequest -> {
            donacionSegmentadaRequest.setIdDonacion(donacion.getId());
            donacionSegmentadaRequest.setIdDonante(donante.getId());
            itemDonacionService.create(donacionSegmentadaRequest); // 👈 El servicio de item ya sabe crear o recuperar el Bien
        });
    }
    @Override
    public DonacionResponse update(Long idDonacion, DonacionRequest request) {
        return null;
        
        //TODO: REVISAR
        Donacion donacion = donacionRepository.findByID(idDonacion);
        Donante donanteDominio = this.getDonanteDominio(request.donante());
        donacion.setFecha(request.fecha());
        donacion.setDescripcion(request.descripcion());
        donacion.setIdDonante(donanteDominio.getId());
        Donacion donacionActualizada = donacionRepository.save(donacion);
        itemDonacionService.deleteByDonacionId(idDonacion);
        this.saveItemsDonacion(request.items(), donacionActualizada, donanteDominio);
        return toResponse(donacionActualizada);
    }
    public void validateRequest(DonacionRequest request) {
        
        //TODO: REVISAR
        if(request == null) throw new BusinessException("El body de la Donacion no debe ser nulo");
        if(request.donante() == null) throw new BusinessException("La Donacion debe tener un Donante");
        if(request.items() == null || request.items().isEmpty()) throw new BusinessException("La Donacion debe tener Items");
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
        
        //TODO: REVISAR
        DonanteResponse donanteResponse = donanteService.toResponse(donanteRepository.findByID(donacion.getIdDonante()));
        return new DonacionResponse(
                donacion.getId(),
                donanteResponse,
                donacion.getFecha(),
                donacion.getDescripcion()
        );
        
    }*/
}
