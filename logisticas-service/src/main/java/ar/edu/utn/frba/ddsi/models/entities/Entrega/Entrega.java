package ar.edu.utn.frba.ddsi.models.entities.Entrega;

import ar.edu.utn.frba.ddsi.Exceptions.EstadoInvalidoException;
import ar.edu.utn.frba.ddsi.models.entities.Camion;
import ar.edu.utn.frba.ddsi.models.entities.Chofer;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.Donacion;
import ar.edu.utn.frba.ddsi.models.entities.EntidadBeneficiaria;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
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
    private String codigo;

    private List<String> fotos = new ArrayList<>();
    private LocalDateTime fechaEntrega;
    private String motivoNoEntrega;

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

    public void marcarEntregada(List<String> fotos) {
        if (estadoEntrega != EstadoEntrega.EN_TRASLADO)
            throw new EstadoInvalidoException("Solo se puede confirmar una entrega EN_TRASLADO");
        this.estadoEntrega = EstadoEntrega.ENTREGADA;
        this.fechaEntrega = LocalDateTime.now();
        if (fotos != null) {
            this.fotos.addAll(fotos);
        }
    }

    public void agregarFotos(List<String> fotos) {
        if (estadoEntrega != EstadoEntrega.ENTREGADA)
            throw new EstadoInvalidoException("Solo se pueden cargar fotos de una entrega ENTREGADA");
        this.fotos.addAll(fotos);
    }

    public void marcarNoRecibida(String motivo) {
        if (estadoEntrega != EstadoEntrega.EN_TRASLADO)
            throw new EstadoInvalidoException("Solo se puede marcar como no recibida una entrega EN_TRASLADO");
        this.estadoEntrega = EstadoEntrega.NO_RECIBIDA;
        this.motivoNoEntrega = motivo;
    }

    public void regresarADeposito() {
        if (estadoEntrega != EstadoEntrega.NO_RECIBIDA)
            throw new EstadoInvalidoException("Solo vuelve al depósito una entrega NO_RECIBIDA");
        this.estadoEntrega = EstadoEntrega.PENDIENTE;
        this.rutaId = null;
        this.camion = null;
    }
}
