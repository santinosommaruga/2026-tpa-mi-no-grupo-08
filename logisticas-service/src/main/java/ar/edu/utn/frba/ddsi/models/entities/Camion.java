package ar.edu.utn.frba.ddsi.models.entities;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.annotation.Id;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "camion")
public class Camion {
    @Id
    private String id;
    @Indexed(unique = true)
    private String patente;
    private Double capacidadVolumen;
    private Double altura;
    private Double capacidadCarga;
    @Indexed(unique = true, sparse = true)
    private Long idChofer;
}
