package ar.edu.utn.frba.ddsi.donaciones.dto.donante;

public record DonanteBusquedaResponse(
        Long idDonante,
        String nombreORazonSocial,
        Long numeroDocumentoOCuil
) {
}
