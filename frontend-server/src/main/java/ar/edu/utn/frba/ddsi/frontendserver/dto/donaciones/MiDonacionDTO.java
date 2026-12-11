package ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

// Donación segmentada del donante, como la devuelve GET /donantes/{id}/donaciones/segmentadas
@JsonIgnoreProperties(ignoreUnknown = true)
public record MiDonacionDTO(
        Long idDonacionSegmentada,
        Long idDonacion,
        Long idSubcategoria,
        List<ItemDonacionDTO> itemsADonar,
        Double cantidad,
        String unidad,
        String estado,
        LocalDate fechaRegistro,
        Historial historialEstados,
        String categoria,
        String subcategoria,
        Long idEntidadBeneficiaria,
        String entidadBeneficiaria
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Historial(List<Estado> historialEstados) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Estado(String estado, LocalDateTime timestamp, String descripcion) {}

    public String bienes() {
        if (itemsADonar == null || itemsADonar.isEmpty()) return "—";
        return String.join(", ", itemsADonar.stream().map(ItemDonacionDTO::descripcionBien).filter(d -> d != null && !d.isBlank()).toList());
    }

    public List<Estado> estados() {
        if (historialEstados == null || historialEstados.historialEstados() == null) return List.of();
        return historialEstados.historialEstados();
    }
}
