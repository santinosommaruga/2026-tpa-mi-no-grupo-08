package ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

public enum EstadoNecesidad {
    CANCELADA,
    NO_CUBIERTA,
    CUBIERTA,
    PARCIALMENTE_CUBIERTA;

    private Set<EstadoNecesidad> proximosEstados;

    static {
        CANCELADA.proximosEstados = Collections.emptySet();
        NO_CUBIERTA.proximosEstados = EnumSet.of(CUBIERTA, PARCIALMENTE_CUBIERTA, CANCELADA);
        CUBIERTA.proximosEstados = EnumSet.of(CANCELADA);
        PARCIALMENTE_CUBIERTA.proximosEstados = EnumSet.of(CUBIERTA, CANCELADA);
    }

    public Set<EstadoNecesidad> proximosEstadosPermitidos() {
        return Collections.unmodifiableSet(proximosEstados);
    }

    public boolean puedeTransicionarA(EstadoNecesidad proximoEstado) {
        return this.proximosEstados.contains(proximoEstado);
    }
}