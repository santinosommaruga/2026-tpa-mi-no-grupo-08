package ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.trazabilidad.EstadoSolicitud;
import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDate;
import java.util.List;
import java.util.Stack;

@Data
@AllArgsConstructor
public class Solicitud {
    private Long id;
    private LocalDate fechaRegistro;
    private TipoSolicitud tipoSolicitud;
    private EntidadBeneficiaria entidadSolicitante;
    private TipoEstadoSolicitud estadoSolicitud;
    private TipoPlazoSolicitud tipoPlazoSolicitud;
    private Stack<EstadoSolicitud> historialEstados;
    public void agregarEstado(EstadoSolicitud estado) {
        historialEstados.push(estado);
    }
}
