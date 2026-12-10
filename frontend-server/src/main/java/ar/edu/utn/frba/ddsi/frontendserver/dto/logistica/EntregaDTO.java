package ar.edu.utn.frba.ddsi.frontendserver.dto.logistica;

import java.time.LocalDateTime;
import java.util.List;

// Entrega de logística. estado: PENDIENTE, EN_TRASLADO, ENTREGADA o NO_RECIBIDA
public record EntregaDTO(
        String id,
        String codigo,
        String estado,
        String rutaId,
        String patenteCamion,
        Long idDonacion,
        Long idDonante,
        Long idEntidadBeneficiaria,
        LocalDateTime fechaEntrega,
        List<String> fotos,
        String motivoNoEntrega,
        LocalDateTime fechaNoEntrega,
        String noEntregaReportadaPor
) {
    public boolean noRecibida() {
        return "NO_RECIBIDA".equals(estado);
    }

    public String reportadaPorTexto() {
        if ("CHOFER".equals(noEntregaReportadaPor)) return "Chofer";
        if ("ENTIDAD".equals(noEntregaReportadaPor)) return "Entidad";
        return "—";
    }

    public boolean pendiente() {
        return "PENDIENTE".equals(estado);
    }

    public boolean enTraslado() {
        return "EN_TRASLADO".equals(estado);
    }
}
