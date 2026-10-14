package ar.edu.utn.frba.ddsi.models.entities.Entrega;

import ar.edu.utn.frba.ddsi.Exceptions.EstadoInvalidoException;
import ar.edu.utn.frba.ddsi.models.entities.Camion;
import ar.edu.utn.frba.ddsi.models.entities.Chofer;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.Donacion;
import ar.edu.utn.frba.ddsi.models.entities.EntidadBeneficiaria;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "entrega")
public class Entrega {
    @Id
    private String id;
    private EstadoEntrega estadoEntrega;

    @Field("camion_id")
    private Camion camion;
    @Field("chofer_id")
    private Chofer chofer;
    private Donacion donacion;
    @Field("entidad_beneficiaria_id")
    private EntidadBeneficiaria entidadBeneficiaria;
    @Indexed
    private String rutaId;
    private String fotos;
    private String codigo;

    public void asignarRuta(String rutaId, Camion camion) {
        if (estadoEntrega != EstadoEntrega.PENDIENTE)
            throw new EstadoInvalidoException("Solo se puede planificar una entrega PENDIENTE");
        this.rutaId = rutaId;
        this.camion = camion;
    }

    public void desasignarRuta() {
        if (estadoEntrega != EstadoEntrega.PENDIENTE)
            throw new EstadoInvalidoException("Solo se puede sacar de la ruta una entrega PENDIENTE");
        this.rutaId = null;
        this.camion = null;
    }

    public void iniciarTraslado() {
        if (estadoEntrega != EstadoEntrega.PENDIENTE || rutaId == null)
            throw new EstadoInvalidoException("Solo se puede iniciar el traslado de una entrega PENDIENTE con ruta asignada");
        this.estadoEntrega = EstadoEntrega.EN_TRASLADO;
    }

    public void marcarEntregada(String fotos) {
        if (estadoEntrega != EstadoEntrega.EN_TRASLADO)
            throw new EstadoInvalidoException("No se puede marcar como entregada");
        this.estadoEntrega = EstadoEntrega.ENTREGADA;
        this.fotos = fotos;
    }

    public void marcarNoRecibida() {
        if (estadoEntrega != EstadoEntrega.EN_TRASLADO) throw new EstadoInvalidoException("No se puede marcar comono recibida");
        this.estadoEntrega = EstadoEntrega.NO_RECIBIDA;
    }

    public void regresarADeposito() {
        if (estadoEntrega != EstadoEntrega.NO_RECIBIDA) throw new EstadoInvalidoException("No se puede marcar regresado al deposito");
        this.estadoEntrega = EstadoEntrega.PENDIENTE;
        this.rutaId = null;
        this.camion = null;
    }
}
