package ar.edu.utn.frba.ddsi.dtos;

public record PosicionRankingDTO(
        Integer posicion,
        Long idDonante,
        String nombreUsuario,
        Integer misionesCompletadas
) {
}
