package ar.edu.utn.frba.ddsi.donaciones.models.entities.donante;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.contacto.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.Representante;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
@Entity
@Data
@Table(name = "donante")
@AllArgsConstructor
@NoArgsConstructor
public class Donante {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombreORazonSocial;
    private Long documentoOCuil;

    @Enumerated(EnumType.STRING)
    private TipoDonante tipoDonante;

    private LocalDate fechaRegistro;

    private LocalDate fechaNacimiento;
    private Character genero;
    private String direccion;

    @Enumerated(EnumType.STRING)
    private TipoJuridico tipoJuridico;
    private String rubro;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "Donante_ID")
    private List<Contacto> contactos;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "Donante_ID")
    private List<Representante> representantes;
}