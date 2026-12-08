package ar.edu.utn.frba.ddsi.models.entities.Entrega;

import ar.edu.utn.frba.ddsi.Exceptions.EstadoInvalidoException;
import ar.edu.utn.frba.ddsi.models.entities.Chofer;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.Donacion;
import ar.edu.utn.frba.ddsi.models.entities.EntidadBeneficiaria;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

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

    private String patenteCamion;
    private Chofer chofer;
    private Donacion donacion;
    private EntidadBeneficiaria entidadBeneficiaria;
    @Indexed
    private String rutaId;
    @Indexed(unique = true, sparse = true)
    private String codigo;

    private List<String> fotos = new ArrayList<>();
    private LocalDateTime fechaEntrega;
    private String motivoNoEntrega;
    private LocalDateTime fechaNoEntrega;
    private ReportanteNoEntrega noEntregaReportadaPor;

    public void asignarRuta(String rutaId, String patenteCamion) {
        if (estadoEntrega != EstadoEntrega.PENDIENTE)
            throw new EstadoInvalidoException("Solo se puede planificar una entrega PENDIENTE");
        this.rutaId = rutaId;
        this.patenteCamion = patenteCamion;
    }

    public void desasignarRuta() {
        if (estadoEntrega != EstadoEntrega.PENDIENTE)
            throw new EstadoInvalidoException("Solo se puede sacar de la ruta una entrega PENDIENTE");
        this.rutaId = null;
        this.patenteCamion = null;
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

    // La entrega queda fallida y señalada para volver al depósito. No pasa a PENDIENTE acá:
    // la donación sigue arriba del camión, y si quedara pendiente el planificador la podría meter en otra ruta
    public void marcarNoRecibida(String motivo, ReportanteNoEntrega reportante) {
        if (estadoEntrega != EstadoEntrega.EN_TRASLADO)
            throw new EstadoInvalidoException("Solo se puede marcar como no recibida una entrega EN_TRASLADO");
        this.estadoEntrega = EstadoEntrega.NO_RECIBIDA;
        this.motivoNoEntrega = motivo;
        this.fechaNoEntrega = LocalDateTime.now();
        this.noEntregaReportadaPor = reportante;
    }

    public void regresarADeposito() {
        if (estadoEntrega != EstadoEntrega.NO_RECIBIDA)
            throw new EstadoInvalidoException("Solo vuelve al depósito una entrega NO_RECIBIDA");
        this.estadoEntrega = EstadoEntrega.PENDIENTE;
        this.rutaId = null;
        this.patenteCamion = null;
    }
}
