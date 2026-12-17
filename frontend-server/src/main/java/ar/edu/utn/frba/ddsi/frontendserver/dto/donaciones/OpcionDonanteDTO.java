package ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones;

// Lo único que necesita el buscador de la pantalla: el id para el formulario y el texto para mostrar
public record OpcionDonanteDTO(Long idDonante, String texto) {

    public static OpcionDonanteDTO de(DonanteDTO donante) {
        String documento = donante.numeroDocumentoOCuil() != null ? " — " + donante.numeroDocumentoOCuil() : "";
        return new OpcionDonanteDTO(donante.idDonante(), donante.nombreORazonSocial() + documento);
    }
}