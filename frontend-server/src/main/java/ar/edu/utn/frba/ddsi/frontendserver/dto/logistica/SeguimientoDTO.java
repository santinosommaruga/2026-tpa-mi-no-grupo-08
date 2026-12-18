package ar.edu.utn.frba.ddsi.frontendserver.dto.logistica;

import java.util.List;

// Entrega en traslado con la ruta de su camión
public record SeguimientoDTO(List<EntregaDTO> entregas, RutaDTO ruta, List<HojaDeRutaDTO.ParadaDTO> paradas,
                             RutaDTO.PosicionDTO deposito) {
    public boolean esPropia(HojaDeRutaDTO.ParadaDTO parada) {
        return parada.idEntrega() != null && entregas.stream().anyMatch(e -> parada.idEntrega().equals(e.id()));
    }

    public HojaDeRutaDTO.ParadaDTO paradaDe(EntregaDTO entrega) {
        return paradas.stream()
                .filter(p -> p.idEntrega() != null && p.idEntrega().equals(entrega.id()))
                .findFirst().orElse(null);
    }
}
