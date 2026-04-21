package ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
@NoArgsConstructor
@AllArgsConstructor
public class Perecedero implements TipoCategoria{

    private LocalDate fechaDeExpiracion;

    @Override
    public boolean estaDisponible(){

        return this.fechaDeExpiracion.isBefore(LocalDate.now());
    }
}
