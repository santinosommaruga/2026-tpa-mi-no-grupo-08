package ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.estados.estadoXdonacion;

import java.util.List;

public record DonacionesPorEstadoResponse(
        String estado,
        List<Long> idsDonaciones
) {
}
