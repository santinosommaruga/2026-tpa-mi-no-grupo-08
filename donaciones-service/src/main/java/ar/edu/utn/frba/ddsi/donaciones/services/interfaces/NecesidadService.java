package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.ColeccionNecesidadesResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.data.NecesidadesSegunSolicitudResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.data.NecesidadesSegunSubcategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.data.estados.CambioEstadoNecesidadRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.data.estados.CambioEstadoNecesidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.data.estados.estadoXNecesidad.NecesidadesSegunEstadoResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.data.estados.necesidadXestado.EstadoNecesidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.data.historial.HistorialEstadoNecesidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.Necesidad;

import java.time.LocalDate;
import java.util.List;

public interface NecesidadService{
    NecesidadResponse create(NecesidadRequest request);
    NecesidadResponse update(Long idNecesidad, NecesidadRequest request);

    ColeccionNecesidadesResponse findAll(LocalDate fechaInicio, LocalDate fechaFin);
    NecesidadResponse findByID(Long id);
    NecesidadesSegunEstadoResponse findByEstado(String estado, LocalDate fechaInicio, LocalDate fechaFin);

    // TODO esto lo usa el service de solicitudes
    NecesidadesSegunSolicitudResponse findBySolicitud(Long idSolicitud);
    // TODO esto lo usa el service de subcategorias
    NecesidadesSegunSubcategoriaResponse findBySubcategoria(Long idSubcategoria, LocalDate fechaInicio, LocalDate fechaFin);

    CambioEstadoNecesidadResponse cambioEstadoNecesidad(Long idNecesidad, CambioEstadoNecesidadRequest request);
    EstadoNecesidadResponse getEstadoNecesidad(Long idNecesidad);
    HistorialEstadoNecesidadResponse getHistorialEstadosNecesidad(Long idNecesidad);

    NecesidadResponse toResponse(Necesidad domain);

    void delete(Long id);
}
