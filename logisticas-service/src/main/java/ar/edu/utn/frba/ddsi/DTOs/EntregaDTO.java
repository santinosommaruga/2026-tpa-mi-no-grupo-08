package ar.edu.utn.frba.ddsi.DTOs;

import ar.edu.utn.frba.ddsi.models.entities.Entrega.EstadoEntrega;
import ar.edu.utn.frba.ddsi.models.entities.Entrega.ReportanteNoEntrega;

import java.time.LocalDateTime;
import java.util.List;

public record EntregaDTO(
        String id,
        String codigo,
        EstadoEntrega estado,
        String rutaId,
        String patenteCamion,
        Long idDonacion,
        Long idDonante,
        Long idEntidadBeneficiaria,
        LocalDateTime fechaEntrega,
        List<String> fotos,
        String motivoNoEntrega,
        LocalDateTime fechaNoEntrega,
        ReportanteNoEntrega noEntregaReportadaPor
) {
}
