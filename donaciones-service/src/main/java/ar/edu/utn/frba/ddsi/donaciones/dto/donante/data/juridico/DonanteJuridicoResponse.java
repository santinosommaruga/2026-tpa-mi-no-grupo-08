package ar.edu.utn.frba.ddsi.donaciones.dto.donante.data.juridico;

import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.representante.RepresentanteResponse;

import java.util.List;

public record DonanteJuridicoResponse(
    Long idDonante,
    String nombre,
    Long cuil,
    String tipoJuridico,
    String rubro,
    String tipoContactoPreferido,
    String telefono,
    String mail,
    String whatsapp,
    List<RepresentanteResponse> representantes
)
implements DonanteResponse {}
