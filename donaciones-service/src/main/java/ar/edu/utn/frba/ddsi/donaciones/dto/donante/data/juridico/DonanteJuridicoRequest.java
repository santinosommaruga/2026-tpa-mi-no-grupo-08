package ar.edu.utn.frba.ddsi.donaciones.dto.donante.data.juridico;

import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.representante.RepresentanteRequest;

import java.util.List;

public record DonanteJuridicoRequest(
    Long idDonante,
    String nombre,
    String cuil,
    String tipoJuridico,
    String rubro,
    String tipoContactoPreferido,
    String telefono,
    String mail,
    String whatsapp,
    List<RepresentanteRequest> representantes
) implements DonanteRequest {}
