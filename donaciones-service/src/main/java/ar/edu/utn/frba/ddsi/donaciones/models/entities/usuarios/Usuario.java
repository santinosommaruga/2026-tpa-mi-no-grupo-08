package ar.edu.utn.frba.ddsi.donaciones.models.entities.usuarios;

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

    // Método para validar permisos dinámicamente consultando las entidades
    public boolean tienePermiso(String nombrePermiso) {
        if (this.rol == null || this.rol.getPermisos() == null) {
            return false;
        }
        return this.rol.getPermisos().stream()
                .anyMatch(p -> p.getNombre().equals(nombrePermiso));
    }
}