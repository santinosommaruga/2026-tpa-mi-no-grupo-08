package ar.edu.utn.frba.ddsi.models.entities.Donacion.Categoria;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "categoria_bien")
public class CategoriaBien {
    @Id
    private Long id;

    @Column(name = "nombre")
    private String nombre;
}