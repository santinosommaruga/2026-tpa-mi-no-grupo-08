package ar.edu.utn.frba.ddsi.frontendserver.dto.logistica;

// Camión como lo manda y lo recibe logística
public record CamionDTO(
        String id,
        String patente,
        Double capacidadVolumen,
        Double altura,
        Double capacidadCarga,
        Long idChofer
) {
}
