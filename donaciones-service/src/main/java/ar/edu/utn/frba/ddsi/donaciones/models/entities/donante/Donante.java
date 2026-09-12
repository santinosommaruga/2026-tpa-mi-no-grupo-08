package ar.edu.utn.frba.ddsi.donaciones.models.entities.donante;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.contacto.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.Representante;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
public class Donante {
    private Long id;
    private String nombreORazonSocial;
    private Long documentoOCuil;
    private TipoDonante tipoDonante;
    private LocalDate fechaRegistro;
    private LocalDate fechaNacimiento;
    private Character genero;
    private String direccion;
    private TipoJuridico tipoJuridico;
    private String rubro;
    private Contacto[] contactos;
    private List<Representante> representantes;
}