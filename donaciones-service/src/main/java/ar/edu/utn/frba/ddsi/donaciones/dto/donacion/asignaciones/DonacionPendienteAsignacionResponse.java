package ar.edu.utn.frba.ddsi.donaciones.dto.donacion.asignaciones;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.ItemDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.Donante;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public record DonacionPendienteAsignacionResponse(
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
    List<PropuestaAsignacionResponse> coincidencias,
    Map<String, List<PropuestaAsignacionResponse>> porAlgoritmo
) {
  public static DonacionPendienteAsignacionResponse fromEntity(
      DonacionSegmentada donacion,
      List<PropuestaAsignacionResponse> coincidencias,
      Map<String, List<PropuestaAsignacionResponse>> porAlgoritmo
  ) {
    Subcategoria subcategoria = donacion.getSubcategoria();
    String nombreCategoria = (subcategoria != null && subcategoria.getCategoria() != null)
        ? subcategoria.getCategoria().getNombre()
        : null;
    String nombreSubcategoria = subcategoria != null ? subcategoria.getNombre() : null;

    Donante donante = donacion.getDonante();
    String nombreDonante = donante != null ? donante.getNombreORazonSocial() : null;
    String tipoDonante = (donante != null && donante.getTipoDonante() != null)
        ? donante.getTipoDonante().name()
        : null;

    List<ItemDonacion> items = donacion.getItemsADonar() != null ? donacion.getItemsADonar() : List.of();
    LocalDate fechaVencimiento = items.stream()
        .filter(Objects::nonNull)
        .map(ItemDonacion::getFechaVencimiento)
        .filter(Objects::nonNull)
        .min(LocalDate::compareTo)
        .orElse(null);

    String descripcionBienes = items.stream()
        .filter(item -> item != null && item.getBien() != null && item.getBien().getDescripcion() != null)
        .map(item -> item.getBien().getDescripcion())
        .filter(desc -> !desc.isBlank())
        .distinct()
        .collect(Collectors.joining(", "));

    return new DonacionPendienteAsignacionResponse(
        donacion.getId(),
        donacion.getDonacion() != null ? donacion.getDonacion().getId() : null,
        donacion.getEstadoActual() != null ? donacion.getEstadoActual().name() : null,
        donacion.getFechaRegistro(),
        nombreCategoria,
        nombreSubcategoria,
        donacion.getCantidad(),
        donacion.getUnidad() != null ? donacion.getUnidad().name() : null,
        fechaVencimiento,
        descripcionBienes.isEmpty() ? null : descripcionBienes,
        nombreDonante,
        tipoDonante,
        coincidencias,
        porAlgoritmo
    );
  }
}
