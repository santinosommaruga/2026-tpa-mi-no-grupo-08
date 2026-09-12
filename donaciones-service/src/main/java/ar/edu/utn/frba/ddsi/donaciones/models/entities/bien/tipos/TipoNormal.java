package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.tipos;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TipoNormal implements TipoBien {
    @Override
    public boolean estaDisponible() {
        return true;
    }
}