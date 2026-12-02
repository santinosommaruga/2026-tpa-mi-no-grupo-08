package ar.edu.utn.frba.ddsi.frontendserver.dto.incentivos;

import java.util.List;

// Lo que muestra el perfil del donante. variacionMensual es el % contra el mes anterior (null si el mes anterior fue 0)
public record PanelImpactoDTO(
        ImpactoDonanteDTO impacto,
        String categoria,
        String mesRanking,
        List<BarraMensualDTO> barras,
        Integer variacionMensual
) {
    // Una barra del gráfico: altura en % respecto del mes con más donaciones
    public record BarraMensualDTO(String etiqueta, String mes, long donaciones, long entregadas, int altura, boolean actual) {
    }
}
