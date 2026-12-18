package ar.edu.utn.frba.ddsi.autenticacion.controllers;

import ar.edu.utn.frba.ddsi.autenticacion.models.entities.usuarios.Usuario;
import ar.edu.utn.frba.ddsi.autenticacion.repositories.interfaces.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

/**
 * Endpoints para otros servicios, no para usuarios: no piden JWT sino la clave interna
 * compartida (INTERNAL_API_KEY) en el encabezado X-Api-Key.
 */
@RestController
@RequestMapping("/api/internos")
public class InternoController {

  private final UsuarioRepository usuarioRepository;
  private final byte[] apiKey;

  public InternoController(UsuarioRepository usuarioRepository,
                           @Value("${internos.api-key:}") String apiKey) {
    this.usuarioRepository = usuarioRepository;
    this.apiKey = apiKey.getBytes(StandardCharsets.UTF_8);
  }

  // Mails de los administradores: logística los usa para avisarles las entregas fallidas
  @GetMapping("/admins/mails")
  public ResponseEntity<List<String>> mailsDeAdmins(@RequestHeader(value = "X-Api-Key", required = false) String clave) {
    if (!claveValida(clave)) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }
    return ResponseEntity.ok(usuarioRepository.findByRol("ADMIN").stream()
        .map(Usuario::getMail)
        .toList());
  }

  // Sin clave configurada rechaza siempre, para que no quede abierto por olvido.
  // MessageDigest.isEqual compara en tiempo constante: no da pistas por lo que tarda
  private boolean claveValida(String clave) {
    return apiKey.length > 0 && clave != null
        && MessageDigest.isEqual(apiKey, clave.getBytes(StandardCharsets.UTF_8));
  }
}
