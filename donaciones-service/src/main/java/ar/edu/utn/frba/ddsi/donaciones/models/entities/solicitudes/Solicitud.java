package ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDate;
@Data
@AllArgsConstructor
public class Solicitud {
    private Long id;
    private LocalDate fechaRegistro;
    private TipoSolicitud tipoSolicitud;
    private EntidadBeneficiaria entidadSolicitante;
    private EstadoSolicitud estadoSolicitud;
    private PlazoSolicitud plazoSolicitud;
}
