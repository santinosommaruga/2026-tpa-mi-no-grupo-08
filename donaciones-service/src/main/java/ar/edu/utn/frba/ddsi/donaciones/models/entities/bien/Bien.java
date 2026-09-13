package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Subcategoria;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
@Entity
@Table(name="Bien")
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
    private String path_foto;
    @Enumerated(EnumType.STRING)
    private TipoBienEnum tipoBien;
    private Boolean usado;
    private LocalDate fechaVencimiento;
    public boolean estaDisponible(LocalDate fecha, Boolean nuevo) {
        return (this.fechaVencimiento != null && this.fechaVencimiento.isAfter(fecha)) || (this.usado != null && nuevo != usado);
    }
}