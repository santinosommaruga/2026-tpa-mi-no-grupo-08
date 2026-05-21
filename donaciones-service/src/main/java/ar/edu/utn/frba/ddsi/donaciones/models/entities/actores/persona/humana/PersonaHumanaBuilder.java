package ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.humana;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.TipoContactoEnum;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class PersonaHumanaBuilder {
    private String nombreCompleto;
    private long documento;
    private Contacto[] contactos = new Contacto[TipoContactoEnum.values().length];

    public PersonaHumanaBuilder conDocumento(String documento) {
        if(documento != null) this.documento = Long.parseLong(documento.trim());
        return this;
    }
    public PersonaHumanaBuilder conNombre(String nombreCompleto) {
        if(nombreCompleto != null) this.nombreCompleto = nombreCompleto.trim();
        return this;
    }
    // TODO Revisar
    // repetir este metodo es una decision de diseño, no creo que valga la pena abstraerlo en una clase PersonaBuilder que sea abstracta
    public PersonaHumanaBuilder conContactos(TipoContactoEnum tipoContacto, String contacto) {
        if(contacto != null) {
            contacto = contacto.replace("-", "").replace(" ", "");
            this.contactos[tipoContacto.ordinal()] = new Contacto(tipoContacto, contacto);
        }
        return this;
    }
    public PersonaHumana build() {
        return new PersonaHumana(this.nombreCompleto, this.documento, Arrays.stream(this.contactos).toList());
    }

}
