package ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

public enum TipoEstadoNecesidad {
    CANCELADA,
    NO_ASIGNADA,
    ASIGNADA,
    PARCIALMENTE_ASIGNADA;

    private Set<TipoEstadoNecesidad> proximosEstados;

    static {
        CANCELADA.proximosEstados = Collections.emptySet();
        NO_ASIGNADA.proximosEstados = EnumSet.of(ASIGNADA, PARCIALMENTE_ASIGNADA, CANCELADA);
        ASIGNADA.proximosEstados = EnumSet.of(CANCELADA);
        PARCIALMENTE_ASIGNADA.proximosEstados = EnumSet.of(ASIGNADA, CANCELADA);
    }

    public Set<TipoEstadoNecesidad> proximosEstadosPermitidos() {
        return Collections.unmodifiableSet(proximosEstados);
    }

    public boolean puedeTransicionarA(TipoEstadoNecesidad proximoEstado) {
        return this.proximosEstados.contains(proximoEstado);
    }
}