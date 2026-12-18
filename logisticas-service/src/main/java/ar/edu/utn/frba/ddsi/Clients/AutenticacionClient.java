package ar.edu.utn.frba.ddsi.Clients;

import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

// Endpoint interno de autenticación: se autentica con la clave compartida entre servicios, no con un JWT
@FeignClient(name = "autenticacion-service", url = "${autenticacion-service.url}")
public interface AutenticacionClient {

  @GetMapping("/api/internos/admins/mails")
  List<String> mailsDeAdmins(@RequestHeader("X-Api-Key") String apiKey);
}
