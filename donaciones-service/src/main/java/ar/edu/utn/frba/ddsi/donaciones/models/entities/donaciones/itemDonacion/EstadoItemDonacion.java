package ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.itemDonacion;
import java.util.EnumSet;
import java.util.Set;

public enum EstadoItemDonacion {
    EN_DEPOSITO {
        @Override
        public Set<EstadoItemDonacion> proximosEstadosPermitidos() {
            return EnumSet.of(ASIGNADA, VENCIDA);
        }
    },
    ASIGNADA {
        @Override
        public Set<EstadoItemDonacion> proximosEstadosPermitidos() {
            return EnumSet.of(LISTA);
        }
    },
    LISTA {
        @Override
        public Set<EstadoItemDonacion> proximosEstadosPermitidos() {
            return EnumSet.of(EN_CAMINO);
        }
    },
    EN_CAMINO {
        @Override
        public Set<EstadoItemDonacion> proximosEstadosPermitidos() {
            return EnumSet.of(ENTREGADA, ENTREGA_FALLIDA);
        }
    },
    ENTREGA_FALLIDA {
        @Override
        public Set<EstadoItemDonacion> proximosEstadosPermitidos() {
            return EnumSet.of(EN_DEPOSITO);
        }
    },
    ENTREGADA {
        @Override
        public Set<EstadoItemDonacion> proximosEstadosPermitidos() {
            return EnumSet.noneOf(EstadoItemDonacion.class);
        }
    },
    VENCIDA {
        @Override
        public Set<EstadoItemDonacion> proximosEstadosPermitidos() {
            return EnumSet.noneOf(EstadoItemDonacion.class);
        }
    };
    public abstract Set<EstadoItemDonacion> proximosEstadosPermitidos();
    public boolean puedeTransicionarA(EstadoItemDonacion proximoEstado) {
        return this.proximosEstadosPermitidos().contains(proximoEstado);
    }
}