package ar.edu.utn.frba.ddsi.models.entities.Entrega;

import ar.edu.utn.frba.ddsi.Exceptions.EstadoInvalidoException;
import ar.edu.utn.frba.ddsi.models.entities.Camion;
import ar.edu.utn.frba.ddsi.models.entities.Chofer;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.Donacion;
import ar.edu.utn.frba.ddsi.models.entities.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.models.entities.Ruta.Ruta;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class Entrega {
    private Long id;
    private EstadoEntrega estadoEntrega;
    private Camion camion;
    private Chofer chofer;
    private Donacion donacion;
    private EntidadBeneficiaria entidadBeneficiaria;
    private Ruta ruta;
    private String fotos;

    public void iniciarTraslado() {
        if (estadoEntrega != EstadoEntrega.PENDIENTE)
            throw new EstadoInvalidoException("solo se puede iniciar traslado desde PENDIENTE");
        this.estadoEntrega = EstadoEntrega.EN_TRANSLADO;
    }

    public void marcarEntregada(String fotos) {
        if (estadoEntrega != EstadoEntrega.EN_TRANSLADO)
            throw new EstadoInvalidoException("No se puede marcar como entregada");
        this.estadoEntrega = EstadoEntrega.ENTREGADA;
        this.fotos = fotos;
    }

    public void marcarNoRecibida() {
        if (estadoEntrega != EstadoEntrega.EN_TRANSLADO) throw new EstadoInvalidoException("No se puede marcar comono recibida");
        this.estadoEntrega = EstadoEntrega.NO_RECIBIDA;
    }

    public void regresarADeposito() {
        if (estadoEntrega != EstadoEntrega.NO_RECIBIDA) throw new EstadoInvalidoException("No se puede marcar regresado al deposito");
        this.estadoEntrega = EstadoEntrega.PENDIENTE;
    }
}
