package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;

public interface GoogleAuthService {
    public GoogleIdToken.Payload verificarToken(String idTokenString) throws Exception;
}
