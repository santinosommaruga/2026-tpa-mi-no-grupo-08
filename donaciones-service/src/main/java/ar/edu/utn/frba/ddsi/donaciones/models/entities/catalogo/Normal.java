package ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo;


//import lombok.NoArgsConstructor;
//
//@NoArgsConstructor
public class Normal implements TipoCategoria{

    @Override
    public boolean estaDisponible(){

        return true;
    }
}
