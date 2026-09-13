package ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes;


import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

public enum TipoEstadoSolicitud {
    CANCELADA,
    ENTREGADA,
    PENDIENTE,
    ASIGNADA;

    private Set<TipoEstadoSolicitud> proximosEstados;

    static {
        CANCELADA.proximosEstados = Collections.emptySet();
        ENTREGADA.proximosEstados = Collections.emptySet();
        PENDIENTE.proximosEstados = EnumSet.of(ASIGNADA, CANCELADA);
        ASIGNADA.proximosEstados = EnumSet.of(ENTREGADA, CANCELADA);
    }

    public Set<TipoEstadoSolicitud> proximosEstadosPermitidos() {
        return Collections.unmodifiableSet(proximosEstados);
    }
    public boolean puedeTransicionarA(TipoEstadoSolicitud proximoEstado) {
        return this.proximosEstados.contains(proximoEstado);
    }
}
