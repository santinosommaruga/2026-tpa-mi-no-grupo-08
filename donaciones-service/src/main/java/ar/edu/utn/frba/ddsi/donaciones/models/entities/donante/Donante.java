package ar.edu.utn.frba.ddsi.donaciones.models.entities.donante;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.contacto.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.Representante;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@Table(name = "donante", indexes = @Index(name = "idx_donante_documento", columnList = "documento_o_cuil"))
@AllArgsConstructor
@NoArgsConstructor
public class Donante {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre_o_razon_social")
    private String nombreORazonSocial;

    @Column(name = "documento_o_cuil")
    private Long documentoOCuil;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_donante")
    private TipoDonante tipoDonante;

    @Column(name = "fecha_registro")
    private LocalDate fechaRegistro;

    @Column(name = "fecha_nacimiento")
    private LocalDate fechaNacimiento;

    private Character genero;
    private String direccion;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_juridico")
    private TipoJuridico tipoJuridico;

    private String rubro;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "donante_id")
    private List<Contacto> contactos = new ArrayList<>();

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "donante_id")
    private List<Representante> representantes = new ArrayList<>();
}
