package ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="Subcategoria")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Subcategoria {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nombre;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "Categoria_ID", nullable = false)
    private Categoria categoria;
    @Enumerated(EnumType.STRING)
    private Unidad unidad;
}