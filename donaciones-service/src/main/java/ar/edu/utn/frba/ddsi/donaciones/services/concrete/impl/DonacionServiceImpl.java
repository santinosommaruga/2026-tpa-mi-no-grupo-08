package ar.edu.utn.frba.ddsi.donaciones.services.concrete.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.ItemDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteHumanoResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteJuridicoResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ConflictException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.itemDonacion.ItemDonacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete.BienRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete.DonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete.DonanteRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete.ItemDonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.concrete.interfaces.DonacionService;
import ar.edu.utn.frba.ddsi.donaciones.services.concrete.interfaces.DonanteService;
import ar.edu.utn.frba.ddsi.donaciones.services.concrete.interfaces.ItemDonacionService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
@AllArgsConstructor
public class DonacionServiceImpl implements DonacionService {
    private final DonacionRepository donacionRepository;
    private final DonanteRepository donanteRepository;

    private final DonanteService donanteService;
    private final ItemDonacionService itemDonacionService;

    @Override
    public DonacionResponse create(DonacionRequest request) {
        validateRequest(request);
        Donante donanteDominio = this.getDonanteDominio(request.donante());
        Donacion donacion = new Donacion(donanteDominio.getId(), request.fecha(), request.descripcion());
        Donacion donacionPersistida = donacionRepository.save(donacion);
        this.saveItemsDonacion(request.items(), donacionPersistida, donanteDominio);
        return toResponse(donacionPersistida);
    }
    private Donante getDonanteDominio(DonanteRequest donanteRequest) {
        if (donanteRequest == null) throw new BusinessException("El donante de la donación no puede ser nulo");
        DonanteResponse donanteResponse = donanteService.create(donanteRequest);
        Long idDonante = switch (donanteResponse) {
            case DonanteHumanoResponse donanteHumanoResponse -> donanteHumanoResponse.id();
            case DonanteJuridicoResponse donanteJuridicoResponse -> donanteJuridicoResponse.id();
            default -> throw new BusinessException("Tipo de Donante Response desconocido");
        };
        return donanteRepository.findByID(idDonante);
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
        DonanteResponse donanteResponse = donanteService.toResponse(donanteRepository.findByID(donacion.getIdDonante()));
        return new DonacionResponse(
                donacion.getId(),
                donanteResponse,
                donacion.getFecha(),
                donacion.getDescripcion()
        );
    }
}
