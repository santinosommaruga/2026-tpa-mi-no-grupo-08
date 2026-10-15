package ar.edu.utn.frba.ddsi.dtos;

public record DifusionInsigniaRequest(
        String nombreUsuario,
        Long idInsignia,
        String nombre,
        String imagen,
        String textoDescriptivo
) {
}
