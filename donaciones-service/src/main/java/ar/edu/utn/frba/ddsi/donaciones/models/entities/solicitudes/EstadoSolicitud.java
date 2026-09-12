package ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes;


import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

public enum EstadoSolicitud {
    CANCELADA,
    ENTREGADA,
    PENDIENTE,
    ASIGNADA;

    private Set<EstadoSolicitud> proximosEstados;

    static {
        CANCELADA.proximosEstados = Collections.emptySet();
        ENTREGADA.proximosEstados = Collections.emptySet();
        PENDIENTE.proximosEstados = EnumSet.of(ASIGNADA, CANCELADA);
        ASIGNADA.proximosEstados = EnumSet.of(ENTREGADA, CANCELADA);
    }

    public Set<EstadoSolicitud> proximosEstadosPermitidos() {
        return Collections.unmodifiableSet(proximosEstados);
    }
    public boolean puedeTransicionarA(EstadoSolicitud proximoEstado) {
        return this.proximosEstados.contains(proximoEstado);
    }
}
