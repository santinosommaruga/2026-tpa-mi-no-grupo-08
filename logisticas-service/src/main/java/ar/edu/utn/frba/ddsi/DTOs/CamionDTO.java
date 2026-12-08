package ar.edu.utn.frba.ddsi.DTOs;

public record CamionDTO(
        String id,
        String patente,
        Double capacidadVolumen,
        Double altura,
        Double capacidadCarga,
        Long idChofer
) {
}
