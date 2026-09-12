package ar.edu.utn.frba.ddsi.models.entities;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.MongoId;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "camion")
public class Camion {
    @MongoId
    private Long id;
    private String patente;
    private Integer capacidadVolumen;
    private Integer altura;
    private Integer capacidadCarga;
}
