package ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.item.ItemDonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.entregas.HistorialEstadoEntregaDonacionSegmentadaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.estados.HistorialEstadoDonacionSegmentadaResponse;

import java.time.LocalDate;
import java.util.List;

public record DonacionSegmentadaResponse(
        Long idDonacionSegmentada,
        Long idDonacion,
        Long idDonante,
        Long idSubcategoria,
        List<ItemDonacionResponse> itemsADonar,
        Double cantidad,
        String unidad,
        Double peso,
        DimensionesDTO dimensiones,
        String estado,
        LocalDate fechaRegistro,
        HistorialEstadoDonacionSegmentadaResponse historialEstados,
        HistorialEstadoEntregaDonacionSegmentadaResponse historialEntregas,
        // Para mostrarla en el panel del donante sin pedir cada dato por separado
        String categoria,
        String subcategoria,
        Long idEntidadBeneficiaria,
        String entidadBeneficiaria
) {}

