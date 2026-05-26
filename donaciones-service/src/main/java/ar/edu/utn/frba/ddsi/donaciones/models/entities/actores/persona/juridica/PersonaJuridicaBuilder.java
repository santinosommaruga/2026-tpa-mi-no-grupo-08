package ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.juridica;

import ar.edu.utn.frba.ddsi.donaciones.exceptions.ConflictException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.Representante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.TipoContactoEnum;

import java.text.Normalizer;
import java.util.*;
import java.util.regex.Pattern;
public class PersonaJuridicaBuilder {
    private Long id;
    private String razonSocial;
    private long cuil;
    private String rubro;
    private TipoJuridico tipoJuridico;
    private Contacto[] contactos = new Contacto[TipoContactoEnum.values().length];
    private Set<Representante> representantes = new HashSet<>();

    // regex para identificar el tipo
    private static final Map<Pattern, TipoJuridico> tiposJuridicos = new LinkedHashMap<>() {{
        put(Pattern.compile("\\b(S\\.?A\\.?|S\\.?R\\.?L\\.?|S\\.?A\\.?S\\.?|(COOP(ERATIVA)?\\.?))\\b", Pattern.CASE_INSENSITIVE), TipoJuridico.EMPRESA);
        put(Pattern.compile("\\b(FUNDACION|ASOCIACION\\.?\\s?CIVIL|A\\.?\\s?CIVIL)\\b",
                Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE), TipoJuridico.ONG);
    }};

    public PersonaJuridicaBuilder conId(Long id) {
        if(id != null) this.id = id;
        return this;
    }
    public PersonaJuridicaBuilder conRazonSocial(String razonSocial) {
        if(razonSocial != null && !razonSocial.isEmpty()) this.razonSocial = razonSocial.trim();
        return this;
    }
    public PersonaJuridicaBuilder conCUIL(String cuil) {
        if(cuil != null && !cuil.isEmpty()) this.cuil = Long.parseLong(cuil.replace(" ", "").replace("-",""));
        return this;
    }
    public PersonaJuridicaBuilder conRubro(String rubro) {
        if(rubro != null && !rubro.isEmpty()) this.rubro = rubro;
        return this;
    }
    public PersonaJuridicaBuilder conTipoJuridico() {
        return this.conTipoJuridico("");
    }
    public PersonaJuridicaBuilder conTipoJuridico(String tipoJuridico) {
        if (tipoJuridico == null || tipoJuridico.trim().isEmpty()) {
            if (razonSocial == null || razonSocial.trim().isEmpty()) {
                return this;
            }
            // Esto lo saque de https://stackoverflow.com/questions/3322152/is-there-a-way-to-get-rid-of-accents-and-convert-a-whole-string-to-regular-lette
            String razonSocial_temp = Normalizer.normalize(razonSocial, Normalizer.Form.NFD).replaceAll("\\p{M}", "");;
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
    public PersonaJuridicaBuilder conContactoPreferido(String tipoContactoPreferido) {
        if (tipoContactoPreferido == null || tipoContactoPreferido.trim().isEmpty()) {
            if (contactos[TipoContactoEnum.MAIL.ordinal()] != null) {
                contactos[TipoContactoEnum.MAIL.ordinal()].setPreferido(true);
            }
            return this;
        }
        TipoContactoEnum contactoPreferido = this.parseContactoPreferido(tipoContactoPreferido);
        if(contactos[contactoPreferido.ordinal()] == null) throw new ConflictException("Se listó el TipoContactoPreferido como " + tipoContactoPreferido + " pero el contacto es nulo");
        contactos[contactoPreferido.ordinal()].setPreferido(true);
        return this;
    }
    private TipoContactoEnum parseContactoPreferido(String tipoContactoPreferido) {
        try {
            return TipoContactoEnum.valueOf(tipoContactoPreferido.toUpperCase().trim());
        } catch (IllegalArgumentException e){
            throw new ConflictException("El contacto Preferido debe ser o MAIL, o TELEFONO, o WHATSAPP. Se obtuvo: " + tipoContactoPreferido);
        }
    }
    private TipoJuridico parseTipoJuridico(String tipoJuridico) {
        // Esto lo saque de https://stackoverflow.com/questions/3322152/is-there-a-way-to-get-rid-of-accents-and-convert-a-whole-string-to-regular-lette
        tipoJuridico = Normalizer.normalize(tipoJuridico, Normalizer.Form.NFD).replaceAll("\\p{M}", "");;
        try {
            return TipoJuridico.valueOf(tipoJuridico.toUpperCase().trim());
        } catch (IllegalArgumentException e) {
            throw new ConflictException("El tipo jurídico debe ser o GUBERNAMENTAL, o EMPRESA, o ONG, o INSTITUCION. Se obtuvo: " + tipoJuridico);
        }
    }
    public PersonaJuridicaBuilder conContacto(TipoContactoEnum tipoContacto, String contacto) {
        if(contacto != null && !contacto.isEmpty()) {
            contacto = contacto.replace("-", "").replace(" ", "");
            this.contactos[tipoContacto.ordinal()] = new Contacto(tipoContacto, contacto);
        }
        return this;
    }
    public PersonaJuridicaBuilder conRepresentantes(Set<Representante> representantes) {
        if(representantes != null) this.representantes.addAll(representantes);
        return this;
    }
    public PersonaJuridica build() {
        return new PersonaJuridica(id, razonSocial, cuil, tipoJuridico, rubro, contactos, representantes);
    }
}
