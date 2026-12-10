package ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.Representante;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "entidad_beneficiaria")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EntidadBeneficiaria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String razonSocial;
    private String direccion;
    private String telefono;
    private Double latitud;
    private Double longitud;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "entidad_beneficiaria_id")
    private List<Representante> representantes = new ArrayList<>();
}
