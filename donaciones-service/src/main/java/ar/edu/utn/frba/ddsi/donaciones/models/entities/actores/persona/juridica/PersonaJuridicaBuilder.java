package ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.juridica;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.TipoContactoEnum;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public class PersonaJuridicaBuilder {
    private String razonSocial;
    private long cuil;
    private Contacto[] contactos = new Contacto[TipoContactoEnum.values().length];
    private TipoJuridico tipoJuridico;

    // regex para identificar el tipo
    private static final Map<Pattern, TipoJuridico> tiposJuridicos = new LinkedHashMap<>() {{
        put(Pattern.compile("\\b(S\\.?A\\.?|S\\.?R\\.?L\\.?|S\\.?A\\.?S\\.?|(COOP(ERATIVA)?\\.?))\\b", Pattern.CASE_INSENSITIVE), TipoJuridico.EMPRESA);
        put(Pattern.compile("\\b(FUNDACI[ÓO]N|ASOCIACI[ÓO]N\\.?\\s?CIVIL|A\\.?\\s?CIVIL)\\b", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE), TipoJuridico.ONG);
    }};

    public PersonaJuridicaBuilder conRazonSocial(String razonSocial) {
        if(razonSocial != null) this.razonSocial = razonSocial.trim();
        return this;
    }
    public PersonaJuridicaBuilder conCUIL(String cuil) {
        if(cuil != null) this.cuil = Long.parseLong(cuil.replace(" ", "").replace("-",""));
        return this;
    }
    public PersonaJuridicaBuilder conTipo(String razonSocial) {
        if(razonSocial != null) {
            for (var entry : tiposJuridicos.entrySet()) {
                if (entry.getKey().matcher(razonSocial).find()) {
                    this.tipoJuridico = entry.getValue();
                    break;
                }
            }
        }
        return this;
    }
    public PersonaJuridicaBuilder conContactos(TipoContactoEnum tipoContacto, String contacto) {
        if(contacto != null) {
            contacto = contacto.replace("-", "").replace(" ", "");
            this.contactos[tipoContacto.ordinal()] = new Contacto(tipoContacto, contacto);
        }
        return this;
    }
    public PersonaJuridica build() {
        return new PersonaJuridica(razonSocial, cuil, tipoJuridico, contactos);
    }
}
