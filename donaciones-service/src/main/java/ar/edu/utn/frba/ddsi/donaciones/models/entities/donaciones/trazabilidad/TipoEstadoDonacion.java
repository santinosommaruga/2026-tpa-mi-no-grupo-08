package ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.trazabilidad;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

public enum TipoEstadoDonacion {
    CANCELADA,
    EN_DEPOSITO,
    ASIGNADA,
    LISTA,
    EN_CAMINO,
    ENTREGA_FALLIDA,
    ENTREGADA,
    VENCIDA;

    private Set<TipoEstadoDonacion> proximosEstados;

    static {
        EN_DEPOSITO.proximosEstados = EnumSet.of(ASIGNADA, VENCIDA, CANCELADA);
        ASIGNADA.proximosEstados = EnumSet.of(LISTA, CANCELADA);
        LISTA.proximosEstados = EnumSet.of(EN_CAMINO, CANCELADA);
        EN_CAMINO.proximosEstados = EnumSet.of(ENTREGADA, ENTREGA_FALLIDA, CANCELADA);
        ENTREGA_FALLIDA.proximosEstados = EnumSet.of(EN_DEPOSITO, CANCELADA);
        CANCELADA.proximosEstados = Collections.emptySet();
        ENTREGADA.proximosEstados = Collections.emptySet();
        VENCIDA.proximosEstados = Collections.emptySet();
    }

    public Set<TipoEstadoDonacion> proximosEstadosPermitidos() {
        return Collections.unmodifiableSet(proximosEstados);
    }

    public boolean puedeTransicionarA(TipoEstadoDonacion proximoEstado) {
        return this.proximosEstados.contains(proximoEstado);
    }
}