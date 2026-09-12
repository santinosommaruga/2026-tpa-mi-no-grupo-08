package ar.edu.utn.frba.ddsi.models.entities.Donacion;

import ar.edu.utn.frba.ddsi.models.entities.Donante;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Donacion {
    private Long id;
    private Long peso;
    private Dimensiones dimensiones;
    private Donante donante;
    public Donacion(Long id, Long peso, Dimensiones dimensiones) {
        this.id = id;
        this.peso = peso;
        this.dimensiones = dimensiones;
    }
}
