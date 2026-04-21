package ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
public class EstadoUso implements TipoCategoria{

    private boolean estaUsado;

    @Override
    public boolean estaDisponible(){

        return !this.estaUsado;
    }
}
