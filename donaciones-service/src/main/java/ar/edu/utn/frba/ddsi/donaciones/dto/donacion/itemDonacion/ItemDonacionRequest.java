package ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion;

import ar.edu.utn.frba.ddsi.donaciones.dto.bien.BienRequest;
import lombok.Data;

@Data
public class ItemDonacionRequest {
    Long idDonacion;
    Long idDonante;
    BienRequest bien;
    int cantidad;
    String unidad;
    String estado;
}
