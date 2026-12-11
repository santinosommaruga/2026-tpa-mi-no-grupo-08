package ar.edu.utn.frba.ddsi.models.entities.Planificacion;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

// Pedido hecho al planificador externo. Se guarda para consultar su resultado por polling
// (sirve aunque el callback no llegue, por ejemplo en una máquina local sin URL pública)
@Data
@NoArgsConstructor
@Document(collection = "solicitud_planificacion")
public class SolicitudPlanificacion {
    public static final String PENDIENTE = "PENDIENTE";
    public static final String COMPLETADA = "COMPLETADA";
    public static final String FALLIDA = "FALLIDA";

    @Id
    private String id;              // requestId (UUID) enviado al planificador
    private String estado = PENDIENTE;
    private int cantidadEntregas;
    private Instant fechaPedido;
    private Instant fechaResolucion;
    private String detalle;         // motivo si falló

    public SolicitudPlanificacion(String id, int cantidadEntregas) {
        this.id = id;
        this.cantidadEntregas = cantidadEntregas;
        this.fechaPedido = Instant.now();
    }

    public void resolver(String estado, String detalle) {
        this.estado = estado;
        this.detalle = detalle;
        this.fechaResolucion = Instant.now();
    }
}
