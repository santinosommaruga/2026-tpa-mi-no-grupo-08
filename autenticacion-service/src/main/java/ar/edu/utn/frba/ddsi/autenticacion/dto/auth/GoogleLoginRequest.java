package ar.edu.utn.frba.ddsi.autenticacion.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GoogleLoginRequest {
  private String idToken; // Token entregado por Google en el frontend
  private String perfil;  // Opcional: DONANTE, ENTIDAD, ADMIN
}