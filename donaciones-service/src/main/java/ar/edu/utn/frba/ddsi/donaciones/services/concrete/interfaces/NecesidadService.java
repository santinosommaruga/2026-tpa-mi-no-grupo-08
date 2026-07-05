package ar.edu.utn.frba.ddsi.donaciones.services.concrete.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.ItemNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.services.GenericService;

import java.util.List;

public interface NecesidadService extends GenericService<ItemNecesidad, NecesidadRequest, NecesidadResponse> {
    List<NecesidadResponse> findByIDSolicitud(Long idSolicitud);
}
