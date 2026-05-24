package ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones;

import java.security.Timestamp;

public class ItemDonacionEnProceso {
    private Long id;
    private int cantidad;
    private EstadoItemDonacion estadoItemDonacion;
    private String descripcion;
    private Timestamp ultimaActualizacion;
}
