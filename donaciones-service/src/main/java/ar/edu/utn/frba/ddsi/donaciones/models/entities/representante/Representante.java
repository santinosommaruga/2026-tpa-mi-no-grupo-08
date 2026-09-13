package ar.edu.utn.frba.ddsi.donaciones.models.entities.representante;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.contacto.Contacto;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Table(name = "Representante")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Representante {

  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  // Esto es para memoria
  @Transient
  private Long idRepresentado;

  @Transient
  @Enumerated(EnumType.STRING)
  private TipoRepresentado tipoRepresentado;

  private String nombre;

  @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
  @JoinColumn(name = "Representante_ID")
  private List<Contacto> contactos;
}