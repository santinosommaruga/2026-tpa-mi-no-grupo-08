package ar.edu.utn.frba.ddsi.DTOs;

import ar.edu.utn.frba.ddsi.models.entities.Contacto;

import java.util.List;

public record CrearEntregaRequest(
        Long idDonacion,
        Double peso,
        DimensionesDTO dimensiones,
        Long idDonante,
        String nombreDonante,
        List<Contacto> contactosDonante,
        Long idEntidadBeneficiaria,
        String direccion,
        Double latitud,
        Double longitud,
        List<Contacto> contactosEntidad
) {
}
