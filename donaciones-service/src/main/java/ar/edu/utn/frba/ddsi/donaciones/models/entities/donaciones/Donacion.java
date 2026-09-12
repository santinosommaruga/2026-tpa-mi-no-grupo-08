package ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
public class Donacion {
    private Long id;
    private Donante donante;
    private LocalDate fechaRegistro;
    private String descripcion;
    private List<Bien> bienes;
}
