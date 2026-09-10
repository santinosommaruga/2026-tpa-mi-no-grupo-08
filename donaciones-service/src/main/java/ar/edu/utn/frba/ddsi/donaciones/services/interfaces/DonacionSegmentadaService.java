package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.DonacionSegmentadaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.DonacionesSegmentadasSegunDonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.DonacionesSegmentadasSegunDonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.DonacionesSegmentadasSegunEstadoResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.DonacionesSegmentadasSegunSubcategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.entregas.CambioEstadoEntregaDonacionSegmentadaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.DonacionSegmentadaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.entregas.CambioEstadoEntregaDonacionSegmentadaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.entregas.HistorialEstadoEntregaDonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.entregas.donacionXentrega.EstadoEntregaDonacionSegmentadaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.estados.CambioEstadoDonacionSegmentadaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.estados.CambioEstadoDonacionSegmentadaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.estados.HistorialEstadoDonacionSegmentadaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.estados.donacionXestado.EstadoDonacionSegmentadaResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.DonacionSegmentada;

import java.time.LocalDate;
import java.util.List;

public interface DonacionSegmentadaService {
    DonacionSegmentadaResponse create(DonacionSegmentadaRequest request);
    DonacionSegmentadaResponse update(Long idDonacionSegmentada, DonacionSegmentadaRequest request);

    List<DonacionSegmentadaResponse> findAll(LocalDate fechaInicio, LocalDate fechaFin);
    DonacionSegmentadaResponse findByID(Long idDonacionSegmentada);
    DonacionesSegmentadasSegunEstadoResponse findByEstado(String estado, LocalDate fechaInicio, LocalDate fechaFin);

    // todo esto lo usa donacion service
    DonacionesSegmentadasSegunDonacionResponse findByDonacion(Long idDonacion);
    // todo esto lo usa subcategoria service
    DonacionesSegmentadasSegunSubcategoriaResponse findBySubcategoria(Long idSubcategoria, LocalDate fechaInicio, LocalDate fechaFin);
    // todo esto lo usa donante service
    DonacionesSegmentadasSegunDonanteResponse findByDonante(Long idDonante);

    CambioEstadoDonacionSegmentadaResponse cambioEstadoDonacionSegmentada(Long idDonacionSegmentada, CambioEstadoDonacionSegmentadaRequest request);
    EstadoDonacionSegmentadaResponse getEstadoDonacionSegmentada(Long idDonacionSegmentada);
    HistorialEstadoDonacionSegmentadaResponse getHistorialEstadosDonacionSegmentada(Long idDonacionSegmentada);

    CambioEstadoEntregaDonacionSegmentadaResponse cambioEstadoEntregaDonacionSegmentada(Long idDonacionSegmentada, CambioEstadoEntregaDonacionSegmentadaRequest request);
    EstadoEntregaDonacionSegmentadaResponse getEstadoEntregaDonacionSegmentada(Long idDonacionSegmentada);
    HistorialEstadoEntregaDonacionResponse getHistorialEstadosEntregaDonacionSegmentada(Long idDonacionSegmentada);

    DonacionSegmentadaResponse toResponse(DonacionSegmentada donacionSegmentada);

    /*TODO: esto deberia existir?*/void deleteByDonacion(Long idDonacion);
    void delete(Long idDonacionSegmentada);
}
