package ar.edu.utn.frba.ddsi.frontendserver.dto.logistica;

import java.util.List;

// Entrega en traslado con la ruta de su camión
public record SeguimientoDTO(EntregaDTO entrega, RutaDTO ruta, List<HojaDeRutaDTO.ParadaDTO> paradas,
                             RutaDTO.PosicionDTO deposito) {
    public boolean esPropia(HojaDeRutaDTO.ParadaDTO parada) {
        return parada.idEntrega() != null && parada.idEntrega().equals(entrega.id());
    }

    public HojaDeRutaDTO.ParadaDTO paradaPropia() {
        return paradas.stream().filter(this::esPropia).findFirst().orElse(null);
    }
}
