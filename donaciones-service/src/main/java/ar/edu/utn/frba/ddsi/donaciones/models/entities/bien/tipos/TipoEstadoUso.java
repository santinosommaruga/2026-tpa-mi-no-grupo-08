package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.tipos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class TipoEstadoUso implements TipoBien {
    private boolean estaUsado;

    @Override
    public boolean estaDisponible() {
        return !this.estaUsado;
    }
}