package ar.edu.utn.frba.ddsi.autenticacion.models.entities.usuarios;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "usuarios")
public class Usuario {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String nombre;

  @Column(name = "nombre_de_usuario", unique = true, nullable = false)
  private String nombreDeUsuario;

  @Column(nullable = false)
  private String contrasenia;

  @ManyToOne(fetch = FetchType.EAGER)
  @JoinColumn(name = "rol_id", nullable = false)
  private Rol rol;

  @Column(name = "donante_id")
  private Long donanteId;

  @Column(name = "entidad_id")
  private Long entidadId;

  @Column(name = "repartidor_id")
  private Long repartidorId;

  @Column(name = "admin_id")
  private Long adminId;

  /**
   * Evalúa si el usuario cuenta con un permiso específico.
   * Si el usuario tiene asignado el permiso "TODOS", devuelve true automáticamente.
   */
  public boolean tienePermiso(String nombrePermiso) {
    if (this.rol == null || this.rol.getPermisos() == null) {
      return false;
    }
    return this.rol.getPermisos().stream()
            .anyMatch(p -> "TODOS".equalsIgnoreCase(p.getNombre()) || p.getNombre().equalsIgnoreCase(nombrePermiso));
  }
}
