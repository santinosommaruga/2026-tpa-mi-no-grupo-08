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

  @Column(name = "mail", unique = true, nullable = false)
  private String mail;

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

  // Hash SHA-256 del token del link de bienvenida (nunca el token en sí). Se borra al usarlo
  @Column(name = "token_activacion", length = 64, unique = true)
  private String tokenActivacion;

  @Column(name = "token_activacion_vence")
  private java.time.LocalDateTime tokenActivacionVence;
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
