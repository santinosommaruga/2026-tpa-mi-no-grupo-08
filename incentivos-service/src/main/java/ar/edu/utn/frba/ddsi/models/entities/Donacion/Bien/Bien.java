package ar.edu.utn.frba.ddsi.models.entities.Donacion.Bien;

import ar.edu.utn.frba.ddsi.models.entities.Donacion.Categoria.SubcategoriaBien;
import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "bien")
public class Bien {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "subcategoria_bien")
    @OneToOne
    private SubcategoriaBien subcategoria;
}
