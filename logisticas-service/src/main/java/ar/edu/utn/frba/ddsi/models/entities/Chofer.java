package ar.edu.utn.frba.ddsi.models.entities;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.MongoId;

@Data
@AllArgsConstructor
@Document(collection = "chofer")
public class Chofer {
    @MongoId
    private Long id;
    private String nombre;
    private String apellido;
    private Integer dni;
}
