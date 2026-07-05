package ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadRequest;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;
@Data
public class SolicitudRequest{
    Long idEntidadBeneficiaria;
    List<NecesidadRequest> necesidades;
    String tipoSolicitud;
    String estado;
    LocalDate fechaRegistro;
    String plazo;
}
