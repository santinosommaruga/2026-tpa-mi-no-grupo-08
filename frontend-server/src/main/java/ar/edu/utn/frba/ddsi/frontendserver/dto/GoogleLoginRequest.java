package ar.edu.utn.frba.ddsi.frontendserver.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GoogleLoginRequest {
    private String idToken; // Token entregado por Google en el frontend
    // }
}