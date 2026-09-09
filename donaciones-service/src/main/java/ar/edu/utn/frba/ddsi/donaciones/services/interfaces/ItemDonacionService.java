package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.DonacionSegmentadaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.entregas.CambioEstadoEntregaDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.DonacionSegmentadaRequest;

import java.util.List;

public interface ItemDonacionService{
    DonacionSegmentadaResponse create(DonacionSegmentadaRequest request);
    DonacionSegmentadaResponse update(Long id, DonacionSegmentadaRequest request);
    List<DonacionSegmentadaResponse> findAll();
    DonacionSegmentadaResponse findByID(Long id);
    void delete(Long id);
    //ItemDonacionResponse toResponse(ItemDonacion domain);
    DonacionSegmentadaResponse updateEstadoItemDonacion(Long idItemDonacion, CambioEstadoEntregaDonacionRequest request);
    void deleteByDonacionId(Long idDonacion);
}
