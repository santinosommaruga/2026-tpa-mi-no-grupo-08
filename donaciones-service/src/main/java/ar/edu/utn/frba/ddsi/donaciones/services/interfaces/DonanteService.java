package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionesSegunDonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.DonacionesSegmentadasSegunDonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.ColeccionDonantesResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteBusquedaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.importacion.EstadoColaImportacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.importacion.ImportacionDonantesRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.importacion.ImportacionDonantesResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.importacion.ImportacionProgresoResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.tipo.DonantesSegunTipoJuridicoResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.tipo.DonantesSegunTipoResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.representantes.RepresentantesSegunDonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.Donante;

import java.time.LocalDate;
import java.util.List;

public interface DonanteService{
    DonanteResponse create(DonanteRequest request);
    boolean crearCredencialesDonante(Long idDonante);

    DonanteResponse update(Long idDonante, DonanteRequest request);

    ImportacionDonantesResponse importarDonantes(ImportacionDonantesRequest request);
    ImportacionProgresoResponse obtenerProgresoImportacion(String path);
    EstadoColaImportacionResponse obtenerEstadoColaImportacion();
    ImportacionDonantesResponse toResponse(String pathArchivo, Long cantidadImportada);

    ColeccionDonantesResponse findAll(LocalDate fechaInicio, LocalDate fechaFin);
    List<DonanteBusquedaResponse> searchByName(String termino);
    DonanteResponse findByID(Long idDonante);

    List<DonanteResponse> buscar(String texto);

    List<DonanteResponse> findByIds(List<Long> ids);

    DonanteResponse findOrCreate(DonanteRequest donanteRequest);

    DonantesSegunTipoResponse findByTipo(String tipo);
    DonantesSegunTipoJuridicoResponse findByTipoJuridico(String tipo);

    DonacionesSegunDonanteResponse findDonaciones(Long idDonante, LocalDate fechaInicio, LocalDate fechaFin);
    DonacionesSegmentadasSegunDonanteResponse findDonacionesSegmentadas(Long idDonante, LocalDate fechaInicio, LocalDate fechaFin);
    RepresentantesSegunDonanteResponse findRepresentantes(Long idDonante);

    Donante getDonante(Long idDonante);
    Donante getDonante(DonanteRequest donanteRequest);


    DonanteResponse toResponse(Donante donante);

    void delete(Long idDonante);

}
