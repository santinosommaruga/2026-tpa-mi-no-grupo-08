package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.tipos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class TipoPerecedero implements TipoBien {
    private LocalDate fechaDeExpiracion;

    @Override
    public boolean estaDisponible() {
        return this.fechaDeExpiracion.isAfter(LocalDate.now());
    }
}