package ar.edu.utn.frba.ddsi.autenticacion.services.interfaces;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;

public interface GoogleAuthService {
  GoogleIdToken.Payload verificarToken(String idTokenString) throws Exception;
}
