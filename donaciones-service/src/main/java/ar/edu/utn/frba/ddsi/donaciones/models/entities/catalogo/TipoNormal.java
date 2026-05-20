package ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo;

public class TipoNormal implements TipoBien {
    @Override
    public boolean estaDisponible() {
        return true;
    }
}