package ar.edu.utn.frba.ddsi.donaciones.services.concrete.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteHumanoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteJuridicoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.importacion.ImportacionDonantesRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.importacion.ImportacionDonantesResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.humana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.juridica.PersonaJuridica;
import ar.edu.utn.frba.ddsi.donaciones.services.GenericService;

import java.util.List;

public interface DonanteService extends GenericService<Donante, DonanteRequest, DonanteResponse> {
    List<DonanteResponse> findAll(String tipo);
    ImportacionDonantesResponse importarDonantes(ImportacionDonantesRequest request);
    ImportacionDonantesResponse toResponse(String pathArchivo, Long cantidadImportada);
    DonanteResponse toResponse(PersonaHumana humano);
    DonanteResponse toResponse(PersonaJuridica juridico);
    DonanteResponse create(DonanteJuridicoRequest request);
    DonanteResponse create(DonanteHumanoRequest request);
    DonanteResponse update(Long id, DonanteJuridicoRequest request);
    DonanteResponse update(Long id, DonanteHumanoRequest request);
}
