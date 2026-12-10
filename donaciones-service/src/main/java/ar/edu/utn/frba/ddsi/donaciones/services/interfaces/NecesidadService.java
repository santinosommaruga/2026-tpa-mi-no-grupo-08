package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidades.ColeccionNecesidadesResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidades.NecesidadRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidades.NecesidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidades.data.NecesidadesSegunSolicitudResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidades.data.NecesidadesSegunSubcategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidades.data.estados.CambioEstadoNecesidadRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidades.data.estados.CambioEstadoNecesidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidades.data.estados.EstadoNecesidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidades.data.estados.NecesidadesSegunEstadoResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidades.data.historial.HistorialEstadoNecesidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.Necesidad;

import java.time.LocalDate;

public interface NecesidadService{
    NecesidadResponse create(NecesidadRequest request);
    NecesidadResponse update(Long idNecesidad, NecesidadRequest request);

    ColeccionNecesidadesResponse findAll(LocalDate fechaInicio, LocalDate fechaFin);
    NecesidadResponse findByID(Long id);
    NecesidadesSegunEstadoResponse findByEstado(String estado, LocalDate fechaInicio, LocalDate fechaFin);

    NecesidadResponse findOrCreate(NecesidadRequest necesidadRequest);

    // Esto lo usa el service de solicitudes
    NecesidadesSegunSolicitudResponse findBySolicitud(Long idSolicitud);
    // Esto lo usa el service de subcategorias
    NecesidadesSegunSubcategoriaResponse findBySubcategoria(Long idSubcategoria, LocalDate fechaInicio, LocalDate fechaFin);

    CambioEstadoNecesidadResponse cambioEstadoNecesidad(Long idNecesidad, CambioEstadoNecesidadRequest request);
    EstadoNecesidadResponse getEstadoActualNecesidad(Long idNecesidad);
    HistorialEstadoNecesidadResponse getHistorialEstadosNecesidad(Long idNecesidad);

    Necesidad getNecesidad(Long idNecesidad);
    Necesidad getNecesidad(NecesidadRequest necesidadRequest);

    NecesidadResponse toResponse(Necesidad domain);

    NecesidadResponse registrarRecepcion(Long idNecesidad, Double cantidadRecibida);
    int renovarNecesidadesRecurrentes(LocalDate hoy);

    void delete(Long idNecesidad);

    void deleteBySolicitud(Long idSolicitud);
    void deleteBySubcategoria(Long idSubcategoria);
}
