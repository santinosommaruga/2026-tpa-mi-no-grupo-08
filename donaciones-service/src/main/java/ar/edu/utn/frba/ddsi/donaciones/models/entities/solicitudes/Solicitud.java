package ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;
import java.util.Stack;

@Data
@AllArgsConstructor
public class Solicitud {
    private Long id;
    private LocalDate fechaRegistro;
    private TipoSolicitud tipoSolicitud;
    private EntidadBeneficiaria entidadSolicitante;
    private EstadoSolicitud estadoSolicitud;
    private TipoPlazoSolicitud tipoPlazoSolicitud;
    private Stack<ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.trazabilidad.EstadoSolicitud> historialEstados;
    public void agregarEstado(ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.trazabilidad.EstadoSolicitud estado) {
        historialEstados.push(estado);
    }
}
