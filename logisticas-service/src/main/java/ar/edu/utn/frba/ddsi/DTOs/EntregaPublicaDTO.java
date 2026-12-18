package ar.edu.utn.frba.ddsi.DTOs;

import java.time.LocalDateTime;
import java.util.List;

// Datos de una entrega ya concretada que se pueden mostrar sin iniciar sesión (mapa público).
// No incluye datos del donante ni contactos: solo dónde se entregó, cuándo y las fotos.
public record EntregaPublicaDTO(
    Long idDonacion,
    LocalDateTime fechaEntrega,
    String direccion,
    double latitud,
    double longitud,
    List<String> fotos
) {
}