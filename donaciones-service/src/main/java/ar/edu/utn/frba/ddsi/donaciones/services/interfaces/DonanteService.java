package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.donante.data.humano.DonanteHumanoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.data.juridico.DonanteJuridicoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.importacion.ImportacionDonantesRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.importacion.ImportacionDonantesResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.NO_USAR.persona.humana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.NO_USAR.persona.juridica.PersonaJuridica;

import java.util.List;

public interface DonanteService{
    DonanteResponse create(DonanteRequest request);
    DonanteResponse update(Long id, DonanteRequest request);
    List<DonanteResponse> findAll();
    DonanteResponse findByID(Long id);
    void delete(Long id);
    DonanteResponse toResponse(Donante domain);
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
