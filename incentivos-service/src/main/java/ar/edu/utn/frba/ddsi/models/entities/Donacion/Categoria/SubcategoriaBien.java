package ar.edu.utn.frba.ddsi.models.entities.Donacion.Categoria;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "subcategoria_bien")
public class SubcategoriaBien {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "nombre")
    private String nombre;
    @Column(name = "categoria_bien")
    @OneToOne
    private CategoriaBien categoria;
}
