package ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.builder;

import ar.edu.utn.frba.ddsi.donaciones.exceptions.ConflictException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.contacto.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.contacto.TipoContactoEnum;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.TipoDonante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.TipoJuridico;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.Representante;
import ar.edu.utn.frba.ddsi.donaciones.utils.EnumHandler;

import java.text.Normalizer;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public class DonanteBuilder {
    private Long id;
    private String nombreORazonSocial;
    private Long documentoOCuil;
    private TipoDonante tipoDonante;
    private LocalDate fechaNacimiento;
    private Character genero;
    private String direccion;
    private TipoJuridico tipoJuridico;
    private String rubro;

    private List<Contacto> contactos = new ArrayList<>();
    private List<Representante> representantes = new ArrayList<>();

    private static final Map<Pattern, TipoJuridico> tiposJuridicos = new LinkedHashMap<>() {{
        put(Pattern.compile("\\b(S\\.?A\\.?|S\\.?R\\.?L\\.?|S\\.?A\\.?S\\.?|(COOP(ERATIVA)?\\.?))\\b", Pattern.CASE_INSENSITIVE), TipoJuridico.EMPRESA);
        put(Pattern.compile("\\b(FUNDACION|ASOCIACION\\.?\\s?CIVIL|A\\.?\\s?CIVIL)\\b",
                Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE), TipoJuridico.ONG);
    }};

    public DonanteBuilder conId(Long id) {
        if (id != null) this.id = id;
        return this;
    }

    public DonanteBuilder conNombreORazonSocial(String nombreORazonSocial) {
        if (nombreORazonSocial != null && !nombreORazonSocial.isEmpty()) this.nombreORazonSocial = nombreORazonSocial.trim();
        return this;
    }

    public DonanteBuilder conDocumento(Long documento) {
        if (documento != null) this.documentoOCuil = documento;
        return this;
    }

    public DonanteBuilder conDocumento(String documento) {
        if (documento != null && !documento.trim().isEmpty()) {
            String limpio = documento.replaceAll("[^0-9]", "");
            if (!limpio.isEmpty()) {
                this.documentoOCuil = Long.parseLong(limpio);
            }
        }
        return this;
    }

    public DonanteBuilder conCuil(String cuil) {
        if (cuil != null && !cuil.trim().isEmpty()) {
            String limpio = cuil.replaceAll("[^0-9]", "");
            if (!limpio.isEmpty()) {
                this.documentoOCuil = Long.parseLong(limpio);
            }
        }
        return this;
    }

    public DonanteBuilder conTipoDonante(TipoDonante tipoDonante) {
        this.tipoDonante = tipoDonante;
        return this;
    }

    public DonanteBuilder conFechaNacimiento(String fechaNacimiento) {
        if (fechaNacimiento != null && !fechaNacimiento.isEmpty()) {
            this.fechaNacimiento = LocalDate.parse(fechaNacimiento);
        }
        return this;
    }

    public DonanteBuilder conFechaNacimiento(LocalDate fechaNacimiento) {
        if (fechaNacimiento != null) {
            this.fechaNacimiento = fechaNacimiento;
        }
        return this;
    }

    public DonanteBuilder conGenero(Character genero) {
        if (genero != null) {
            this.genero = genero;
        }
        return this;
    }

    public DonanteBuilder conDireccion(String direccion) {
        if (direccion != null && !direccion.isEmpty()) {
            this.direccion = direccion.trim();
        }
        return this;
    }

    public DonanteBuilder conTipoJuridico(String tipoJuridico) {
        if (tipoJuridico == null || tipoJuridico.trim().isEmpty()) {
            if (nombreORazonSocial == null || nombreORazonSocial.trim().isEmpty()) {
                return this;
            }
            String razonSocial_temp = Normalizer.normalize(nombreORazonSocial, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
            for (var entry : tiposJuridicos.entrySet()) {
                if (entry.getKey().matcher(razonSocial_temp).find()) {
                    this.tipoJuridico = entry.getValue();
                    break;
                }
            }
            return this;
        }
        this.tipoJuridico = this.parseTipoJuridico(tipoJuridico);
        return this;
    }

    public DonanteBuilder conRubro(String rubro) {
        if (rubro != null && !rubro.isEmpty()) this.rubro = rubro;
        return this;
    }

    public DonanteBuilder conRepresentantes(List<Representante> representantes) {
        if (representantes != null) this.representantes.addAll(representantes);
        return this;
    }


    public DonanteBuilder conContacto(TipoContactoEnum tipoContacto, String contacto) {
        // Vacío, espacios o el texto "null" del CSV = sin ese contacto
        if (contacto != null && !contacto.isBlank() && !"null".equalsIgnoreCase(contacto.trim())) {
            String contactoLimpio = contacto.replace("-", "").replace(" ", "");
            this.contactos.add(new Contacto(tipoContacto, contactoLimpio));
        }
        return this;
    }

    public DonanteBuilder conContactos(List<Contacto> contactos) {
        if (contactos != null) {
            this.contactos.addAll(contactos);
        }
        return this;
    }

    public DonanteBuilder conContactoPreferido(String tipoContactoPreferido) {
        if (tipoContactoPreferido == null || tipoContactoPreferido.trim().isEmpty()) {
            this.contactos.stream()
                    .filter(c -> c.getTipoContactoEnum() == TipoContactoEnum.MAIL)
                    .findFirst()
                    .ifPresent(c -> c.setPreferido(true));
            return this;
        }

        TipoContactoEnum contactoPreferidoEnum = this.parseContactoPreferido(tipoContactoPreferido);

        Contacto contactoEncontrado = this.contactos.stream()
                .filter(c -> c.getTipoContactoEnum() == contactoPreferidoEnum)
                .findFirst()
                .orElseThrow(() -> new ConflictException("Se listó el TipoContactoPreferido como " + tipoContactoPreferido + " pero el contacto es nulo"));

        contactoEncontrado.setPreferido(true);
        return this;
    }

    private TipoContactoEnum parseContactoPreferido(String tipoContactoPreferido) {
        return EnumHandler.getEnumValueOrThrow(TipoContactoEnum.class, tipoContactoPreferido);
    }

    private TipoJuridico parseTipoJuridico(String tipoJuridico) {
        return EnumHandler.getEnumValueOrThrow(TipoJuridico.class, tipoJuridico);
    }

    public Donante build() {
        return new Donante(
                this.id,
                this.nombreORazonSocial,
                this.documentoOCuil,
                this.tipoDonante,
                LocalDate.now(),
                this.fechaNacimiento,
                this.genero,
                this.direccion,
                this.tipoJuridico,
                this.rubro,
                this.contactos,
                this.representantes
        );
    }
}
