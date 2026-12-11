package ar.edu.utn.frba.ddsi.frontendserver.services;

import ar.edu.utn.frba.ddsi.frontendserver.clients.DonacionesClient;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.DonanteDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.RepresentanteDTO;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// El donante edita sus datos de contacto. Nombre, documento y mail no se editan desde acá:
// el mail es el usuario con el que inicia sesión y los datos de identidad los valida la administración.
@Service
public class PerfilDonanteService {
    private final DonacionesClient donacionesClient;

    public PerfilDonanteService(DonacionesClient donacionesClient) {
        this.donacionesClient = donacionesClient;
    }

    public record CambiosPerfil(String direccion, String telefono, String whatsapp, String tipoContactoPreferido) {}

    // Devuelve los errores por campo; vacío si se guardó
    public Map<String, String> actualizar(Long idDonante, CambiosPerfil cambios) {
        Map<String, String> errores = validar(cambios);
        if (!errores.isEmpty()) return errores;

        DonanteDTO actual = donacionesClient.donante(idDonante);
        String preferido = cambios.tipoContactoPreferido();
        String valorPreferido = switch (preferido) {
            case "TELEFONO" -> cambios.telefono();
            case "WHATSAPP" -> cambios.whatsapp();
            default -> actual.mail();
        };
        if (valorPreferido == null || valorPreferido.isBlank()) {
            errores.put("tipoContactoPreferido", "Cargá el dato del medio que elegiste como preferido.");
            return errores;
        }

        // El PUT de donaciones reemplaza al donante completo: se mandan sus datos actuales con los cambios
        Map<String, Object> request = new HashMap<>();
        request.put("tipoDonante", actual.tipoDonante());
        request.put("nombreORazonSocial", actual.nombreORazonSocial());
        request.put("numeroDocumentoOCuil", actual.numeroDocumentoOCuil());
        request.put("tipoJuridico", actual.tipoJuridico());
        request.put("rubro", actual.rubro());
        request.put("fechaDeNacimiento", actual.fechaDeNacimiento());
        request.put("genero", actual.genero());
        request.put("mail", actual.mail());
        request.put("direccion", cambios.direccion().trim());
        request.put("telefono", limpio(cambios.telefono()));
        request.put("whatsapp", limpio(cambios.whatsapp()));
        request.put("tipoContactoPreferido", preferido);
        // Si es jurídico hay que reenviar sus representantes: si no, el PUT los borra
        if ("JURIDICO".equals(actual.tipoDonante())) {
            request.put("representantes", representantes(actual.representantes()));
        }
        donacionesClient.actualizarDonante(idDonante, request);
        return errores;
    }

    private Map<String, String> validar(CambiosPerfil c) {
        Map<String, String> errores = new LinkedHashMap<>();
        if (c.direccion() == null || c.direccion().isBlank()) errores.put("direccion", "La dirección es obligatoria.");
        else if (c.direccion().trim().length() > 200) errores.put("direccion", "La dirección es demasiado larga.");
        if (c.telefono() != null && !c.telefono().isBlank() && !telefonoValido(c.telefono()))
            errores.put("telefono", "Ingresá un teléfono válido (solo números, espacios, + y -).");
        if (c.whatsapp() != null && !c.whatsapp().isBlank() && !telefonoValido(c.whatsapp()))
            errores.put("whatsapp", "Ingresá un WhatsApp válido (solo números, espacios, + y -).");
        if (!List.of("MAIL", "TELEFONO", "WHATSAPP").contains(c.tipoContactoPreferido()))
            errores.put("tipoContactoPreferido", "Elegí un medio de contacto preferido.");
        return errores;
    }

    private static boolean telefonoValido(String t) {
        String s = t.trim();
        return s.matches("[+0-9 ()-]{6,25}") && s.replaceAll("\\D", "").length() >= 6;
    }

    private static String limpio(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    private static List<Map<String, Object>> representantes(List<RepresentanteDTO> reps) {
        if (reps == null) return List.of();
        return reps.stream().map(r -> {
            Map<String, Object> m = new HashMap<>();
            m.put("idRepresentante", r.idRepresentante());
            m.put("idRepresentado", r.idRepresentado());
            m.put("tipoRepresentado", r.tipoRepresentado());
            m.put("tipoContactoPreferido", r.tipoContactoPreferido());
            m.put("nombre", r.nombre());
            m.put("telefono", r.telefono());
            m.put("mail", r.mail());
            m.put("whatsapp", r.whatsapp());
            return m;
        }).toList();
    }
}
