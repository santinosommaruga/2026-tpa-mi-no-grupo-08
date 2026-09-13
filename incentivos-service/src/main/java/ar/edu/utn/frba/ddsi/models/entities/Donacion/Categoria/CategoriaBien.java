package ar.edu.utn.frba.ddsi.models.entities.Donacion.Categoria;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "categoria_bien")
public class CategoriaBien {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "nombre")
    private String nombre;
}
