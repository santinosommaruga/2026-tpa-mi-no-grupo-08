package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionesSegunDonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.DonacionesSegmentadasSegunDonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.data.humano.DonanteHumanoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.data.juridico.DonanteJuridicoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.data.juridico.tipo.DonantesSegunTipoJuridicoResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.data.tipo.DonantesSegunTipoResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.importacion.ImportacionDonantesRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.importacion.ImportacionDonantesResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.representante.RepresentantesSegunDonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.Donante;

import java.util.List;

public interface DonanteService{
    DonanteResponse create(DonanteRequest request);
    DonanteResponse create(DonanteJuridicoRequest request);
    DonanteResponse create(DonanteHumanoRequest request);

    DonanteResponse update(Long idDonante, DonanteRequest request);
    DonanteResponse update(Long idDonante, DonanteJuridicoRequest request);
    DonanteResponse update(Long idDonante, DonanteHumanoRequest request);

    ImportacionDonantesResponse importarDonantes(ImportacionDonantesRequest request);
    ImportacionDonantesResponse toResponse(String pathArchivo, Long cantidadImportada);

    List<DonanteResponse> findAll();
    DonanteResponse findByID(Long idDonante);
    DonantesSegunTipoResponse findByTipo(String tipo);
    DonantesSegunTipoJuridicoResponse findByTipoJuridico(String tipo);

    DonacionesSegunDonanteResponse findDonaciones(Long idDonante);
    DonacionesSegmentadasSegunDonanteResponse findDonacionesSegmentadas(Long idDonante);
    RepresentantesSegunDonanteResponse findRepresentantes(Long idDonante);

    DonanteResponse toResponse(Donante donante);

    void delete(Long id);
}
