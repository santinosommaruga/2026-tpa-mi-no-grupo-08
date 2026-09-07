package ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.trazabilidad;
import java.util.EnumSet;
import java.util.Set;

public enum EstadoDonacion {
    EN_DEPOSITO {
        @Override
        public Set<EstadoDonacion> proximosEstadosPermitidos() {
            return EnumSet.of(ASIGNADA, VENCIDA);
        }
    },
    ASIGNADA {
        @Override
        public Set<EstadoDonacion> proximosEstadosPermitidos() {
            return EnumSet.of(LISTA);
        }
    },
    LISTA {
        @Override
        public Set<EstadoDonacion> proximosEstadosPermitidos() {
            return EnumSet.of(EN_CAMINO);
        }
    },
    EN_CAMINO {
        @Override
        public Set<EstadoDonacion> proximosEstadosPermitidos() {
            return EnumSet.of(ENTREGADA, ENTREGA_FALLIDA);
        }
    },
    ENTREGA_FALLIDA {
        @Override
        public Set<EstadoDonacion> proximosEstadosPermitidos() {
            return EnumSet.of(EN_DEPOSITO);
        }
    },
    ENTREGADA {
        @Override
        public Set<EstadoDonacion> proximosEstadosPermitidos() {
            return EnumSet.noneOf(EstadoDonacion.class);
        }
    },
    VENCIDA {
        @Override
        public Set<EstadoDonacion> proximosEstadosPermitidos() {
            return EnumSet.noneOf(EstadoDonacion.class);
        }
    };
    public abstract Set<EstadoDonacion> proximosEstadosPermitidos();
    public boolean puedeTransicionarA(EstadoDonacion proximoEstado) {
        return this.proximosEstadosPermitidos().contains(proximoEstado);
    }
}