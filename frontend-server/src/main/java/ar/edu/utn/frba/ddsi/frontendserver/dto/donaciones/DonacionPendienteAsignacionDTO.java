package ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public record DonacionPendienteAsignacionDTO(
    Long idDonacionSegmentada,
    Long idDonacion,
    String estado,
    LocalDate fechaRegistro,
    String categoria,
    String subcategoria,
    Double cantidad,
    String unidad,
    LocalDate fechaVencimiento,
    String descripcionBienes,
    String nombreDonante,
    String tipoDonante,
    List<PropuestaAsignacionResponseDTO> coincidencias,
    Map<String, List<PropuestaAsignacionResponseDTO>> porAlgoritmo
) {}
