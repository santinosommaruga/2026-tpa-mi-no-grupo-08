package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.ColeccionDonacionSegmentadaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.DonacionSegmentadaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.*;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.entregas.CambioEstadoEntregaDonacionSegmentadaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.DonacionSegmentadaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.entregas.CambioEstadoEntregaDonacionSegmentadaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.entregas.HistorialEstadoEntregaDonacionSegmentadaResponse;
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

    ColeccionDonacionSegmentadaResponse findAll(LocalDate fechaInicio, LocalDate fechaFin);
    DonacionSegmentadaResponse findByID(Long idDonacionSegmentada);
    DonacionesSegmentadasSegunEstadoResponse findByEstado(String estado, LocalDate fechaInicio, LocalDate fechaFin);
    DonacionesSegmentadasSegunEstadoEntregaResponse findByEstadoEntrega(String estado, LocalDate fechaInicio, LocalDate fechaFin);

    DonacionSegmentadaResponse findOrCreate(DonacionSegmentadaRequest request);

    // todo esto lo usa donacion service
    DonacionesSegmentadasSegunDonacionResponse findByDonacion(Long idDonacion);
    // todo esto lo usa subcategoria service
    DonacionesSegmentadasSegunSubcategoriaResponse findBySubcategoria(Long idSubcategoria, LocalDate fechaInicio, LocalDate fechaFin);
    // todo esto lo usa donante service
    DonacionesSegmentadasSegunDonanteResponse findByDonante(Long idDonante, LocalDate fechaInicio, LocalDate fechaFin);

    CambioEstadoDonacionSegmentadaResponse cambioEstadoDonacionSegmentada(Long idDonacionSegmentada, CambioEstadoDonacionSegmentadaRequest request);
    EstadoDonacionSegmentadaResponse getEstadoActualDonacionSegmentada(Long idDonacionSegmentada);
    HistorialEstadoDonacionSegmentadaResponse getHistorialEstadosDonacionSegmentada(Long idDonacionSegmentada);

    CambioEstadoEntregaDonacionSegmentadaResponse cambioEstadoEntregaDonacionSegmentada(Long idDonacionSegmentada, CambioEstadoEntregaDonacionSegmentadaRequest request);
    EstadoEntregaDonacionSegmentadaResponse getEstadoEntregaActualDonacionSegmentada(Long idDonacionSegmentada);
    HistorialEstadoEntregaDonacionSegmentadaResponse getHistorialEstadosEntregaDonacionSegmentada(Long idDonacionSegmentada);

    DonacionSegmentada getDonacionSegmentada(Long idDonacionSegmentada);
    DonacionSegmentada getDonacionSegmentada(DonacionSegmentadaRequest request);

    DonacionSegmentadaResponse toResponse(DonacionSegmentada donacionSegmentada);

    /*TODO: esto deberia existir?*/void deleteByDonacion(Long idDonacion);
    void delete(Long idDonacionSegmentada);

}
