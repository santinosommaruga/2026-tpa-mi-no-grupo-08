package ar.edu.utn.frba.ddsi.autenticacion.dto.usuarios;

import ar.edu.utn.frba.ddsi.autenticacion.models.entities.usuarios.Permiso;
import ar.edu.utn.frba.ddsi.autenticacion.models.entities.usuarios.Rol;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserRolesPermissionsDTO {
  private String username;
  private Rol rol;
  private List<Permiso> permisos;
}