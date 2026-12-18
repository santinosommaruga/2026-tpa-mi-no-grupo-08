package ar.edu.utn.frba.ddsi.donaciones.dto.donacion.item;

import java.time.LocalDate;

public record ItemDonacionRequest(
        Long idItemDonacion,
        Long idBien,
        Double cantidad,
        Boolean usado,
        LocalDate fechaVencimiento,
        String path_foto,
        Double peso,
        Double alto,
        Double ancho,
        Double profundidad
) {
    public ItemDonacionRequest(Long idItemDonacion, Long idBien, Double cantidad, Boolean usado, LocalDate fechaVencimiento, String path_foto) {
        this(idItemDonacion, idBien, cantidad, usado, fechaVencimiento, path_foto, null, null, null, null);
    }

    public boolean tieneBultoCompleto() {
        return positivo(peso) && positivo(alto) && positivo(ancho) && positivo(profundidad);
    }

    private static boolean positivo(Double valor) {
        return valor != null && valor > 0;
    }
}
