package ar.edu.utn.frba.ddsi.models.entities.Donacion;

import ar.edu.utn.frba.ddsi.models.entities.Donante;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Field;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Donacion {
    private Long id;
    private Double peso;
    private Dimensiones dimensiones;
    @Field("donante_id")
    private Donante donante;
    public Donacion(Long id, Double peso, Dimensiones dimensiones) {
        this.id = id;
        this.peso = peso;
        this.dimensiones = dimensiones;
    }
}
