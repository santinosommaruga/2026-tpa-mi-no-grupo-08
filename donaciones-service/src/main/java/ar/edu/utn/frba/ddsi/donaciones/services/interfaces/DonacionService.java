package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.Donacion;

import java.util.List;

public interface DonacionService{
    DonacionResponse create(DonacionRequest request);
    DonacionResponse update(Long id, DonacionRequest request);
    List<DonacionResponse> findAll();
    DonacionResponse findByID(Long id);
    void delete(Long id);
    DonacionResponse toResponse(Donacion domain);
    void procesoMatchmaking();
    void asignarDonacionDePropuesta(Long idPropuesta);
}
