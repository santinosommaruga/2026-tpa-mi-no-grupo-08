package ar.edu.utn.frba.ddsi.donaciones.dto.metrics;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDate;

/**
 * DTO para representar una donación destacada en la Landing Page.
 * Mapeo de campos requeridos:
 * - categoria: DonacionSegmentada.Subcategoria.Categoria.nombre
 * - descripcionBien: DonacionSegmentada.ItemDonacion.Bien.descripcion
 * - fechaDonacion: DonacionSegmentada.Donacion.fechaRegistro
 * - cantidad: DonacionSegmentada.ItemDonacion.Cantidad
 * - unidad: DonacionSegmentada.unidad.name
 * - entidadBeneficiaria: "Acá va el nombre de la Entidad Beneficiaria" (placeholder para asignación futura)
 * - path_foto: Foto del item donado
 */
public record DonacionDestacadaDTO(
        Long idDonacionSegmentada,
        String categoria,
        String descripcionBien,
        LocalDate fechaDonacion,
        Double cantidad,
        String unidad,
        String entidadBeneficiaria,
        @JsonProperty("pathFoto") @JsonAlias({"path_foto", "pathFoto"}) String pathFoto
) {
}
