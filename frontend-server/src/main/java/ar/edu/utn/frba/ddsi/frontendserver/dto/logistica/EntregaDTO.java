package ar.edu.utn.frba.ddsi.frontendserver.dto.logistica;

import java.time.LocalDateTime;
import java.util.List;

// Entrega (/logisticas-service/entregas). estado: PENDIENTE | EN_TRASLADO | ENTREGADA | NO_RECIBIDA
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
        String motivoNoEntrega
) {
    public boolean pendiente() {
        return "PENDIENTE".equals(estado);
    }

    public boolean enTraslado() {
        return "EN_TRASLADO".equals(estado);
    }
}
