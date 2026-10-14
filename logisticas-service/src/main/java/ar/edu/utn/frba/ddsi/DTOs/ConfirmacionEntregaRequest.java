package ar.edu.utn.frba.ddsi.DTOs;

import java.util.List;

public record ConfirmacionEntregaRequest(
        List<String> fotos
) {
}
