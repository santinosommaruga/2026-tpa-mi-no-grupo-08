package ar.edu.utn.frba.ddsi.autenticacion.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {
    private String username;
    private String mail;
    private String password;
    private String nombre;
    private String rol;
    private Long idDonante;
    private Long idEntidadBeneficiaria;
    private Long idEntidad;
    private Long idRepartidor;
    private Long idAdmin;
    // true: si ya hay un usuario con ese mail no se lo modifica y se responde 409 (lo usa la carga masiva de donantes)
    private Boolean soloSiNoExiste;
}
