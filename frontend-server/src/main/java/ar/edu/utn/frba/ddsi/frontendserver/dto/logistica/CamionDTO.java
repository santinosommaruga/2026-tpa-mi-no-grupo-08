package ar.edu.utn.frba.ddsi.frontendserver.dto.logistica;

// Camión tal como lo devuelve y lo recibe logisticas-service (/logisticas-service/camiones)
public record CamionDTO(
        String id,
        String patente,
        Double capacidadVolumen,
        Double altura,
        Double capacidadCarga
) {
}
