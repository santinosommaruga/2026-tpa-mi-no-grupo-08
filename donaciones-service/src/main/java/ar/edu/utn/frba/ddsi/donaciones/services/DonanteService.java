package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.create.CreateDonanteHumanoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.create.CreateDonanteJuridicoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.importacion.ImportacionDonantesRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.importacion.ImportacionDonantesResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.update.UpdateDonanteHumanoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.update.UpdateDonanteJuridicoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.representante.UpdateRepresentantesToDonanteEntidadRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.humana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.juridica.PersonaJuridica;

import java.util.List;

public interface DonanteService {
    DonanteResponse crearHumano(CreateDonanteHumanoRequest request);
    DonanteResponse crearJuridico(CreateDonanteJuridicoRequest request);
    List<DonanteResponse> findAll(String tipo);
    DonanteResponse actualizarHumano(Long idDonante, UpdateDonanteHumanoRequest request);
    DonanteResponse actualizarJuridico(Long idDonante, UpdateDonanteJuridicoRequest request);
    DonanteResponse findByID(Long id);
    void deleteByID(Long idDonante);

    // TODO IMPLEMENTAR
    // DonanteResponse actualizarRepresentantes(Long idJuridico, UpdateRepresentantesToDonanteEntidadRequest request);

    ImportacionDonantesResponse importarDonantes(ImportacionDonantesRequest request);
    ImportacionDonantesResponse toResponse(String pathArchivo, Long cantidadImportada);

    DonanteResponse toResponse(Donante donante);
    DonanteResponse toResponse(PersonaHumana humano);
    DonanteResponse toResponse(PersonaJuridica juridico);

}
