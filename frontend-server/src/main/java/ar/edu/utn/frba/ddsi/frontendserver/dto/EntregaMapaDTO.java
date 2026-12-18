package ar.edu.utn.frba.ddsi.frontendserver.dto;

import java.util.List;

// Una entrega para mostrar en el mapa público y en su lista lateral.
// latitud y longitud quedan en null si logística no tiene la entrega (se muestra en la lista pero sin marcador).
public record EntregaMapaDTO(
    Long idDonacion,
    String descripcion,
    String categoria,
    Double cantidad,
    String unidad,
    String entidad,
    String fechaEntrega,
    String direccion,
    Double latitud,
    Double longitud,
    List<String> fotos
) {
}