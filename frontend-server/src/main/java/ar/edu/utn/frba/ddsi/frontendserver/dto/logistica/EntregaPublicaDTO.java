package ar.edu.utn.frba.ddsi.frontendserver.dto.logistica;

import java.time.LocalDateTime;
import java.util.List;

// Entrega ya concretada que logística publica sin datos del donante (mapa público)
public record EntregaPublicaDTO(
    Long idDonacion,
    LocalDateTime fechaEntrega,
    String direccion,
    double latitud,
    double longitud,
    List<String> fotos
) {
}
