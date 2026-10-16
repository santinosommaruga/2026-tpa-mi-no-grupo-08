package ar.edu.utn.frba.ddsi.frontendserver.dto.logistica;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

// Formulario de confirmación de recepción de una entrega (th:object)
@Data
@NoArgsConstructor
public class RecepcionForm {
    public static final String RECIBIDA = "RECIBIDA";
    public static final String NO_RECIBIDA = "NO_RECIBIDA";

    private String resultado = RECIBIDA;
    private String motivo;                              // obligatorio si no se recibió
    private List<MultipartFile> fotos = new ArrayList<>(); // evidencia de la recepción

    public boolean noRecibida() {
        return NO_RECIBIDA.equals(resultado);
    }
}
