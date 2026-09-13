package ar.edu.utn.frba.ddsi.models.entities.Insignia;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Entity
@Table(name = "insignia")
public class Insignia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre")
    private String nombre;

    @Column(name = "imagen")
    private String imagen;

    @Column(name = "texto_descriptivo")
    private String textoDescriptivo;

    public Insignia(Long id, String nombre, String imagen, String textoDescriptivo) {
        this.id = id;
        this.nombre = nombre;
        this.imagen = imagen;
        this.textoDescriptivo = textoDescriptivo;
    }
}