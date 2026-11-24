package ar.edu.utn.frba.ddsi.frontendserver.dto.incentivos;

// Un mes de la evolución, con formato "2026-11"
public record ImpactoMensualDTO(
        String mes,
        long donaciones,
        long entregadas
) {
}
