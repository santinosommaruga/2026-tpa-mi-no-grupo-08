package ar.edu.utn.frba.ddsi.donaciones.dto.donante;

import java.util.List;

public record DonanteJuridicoResponse
(
    Long id,
    String nombre,
    Long cuil,
    String tipoJuridico,
    String rubro,
    List<Long> representantes,
    String telefono,
    String mail,
    String whatsapp
)
implements DonanteResponse{}
