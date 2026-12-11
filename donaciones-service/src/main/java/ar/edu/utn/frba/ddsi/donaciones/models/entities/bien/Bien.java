package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Subcategoria;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
@Entity
@Table(name="bien")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Bien {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "Subcategoria_ID", nullable = false)
    private Subcategoria subcategoria;
    private String descripcion;
    @Enumerated(EnumType.STRING)
    private TipoBienEnum tipoBien;
}