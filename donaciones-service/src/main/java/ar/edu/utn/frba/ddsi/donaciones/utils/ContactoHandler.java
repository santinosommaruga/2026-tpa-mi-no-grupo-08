package ar.edu.utn.frba.ddsi.donaciones.utils;

import ar.edu.utn.frba.ddsi.donaciones.exceptions.ConflictException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.TipoContactoEnum;
import org.springframework.stereotype.Component;

@Component
public class ContactoHandler {
    public Contacto[] getContactosOrThrow(String tipoContactoPreferido, String mail, String telefono, String whatsapp) {
        Contacto[] contactos = new Contacto[TipoContactoEnum.values().length];
        if(mail != null) contactos[TipoContactoEnum.MAIL.ordinal()] = new Contacto(TipoContactoEnum.MAIL, mail);
        if(telefono != null) contactos[TipoContactoEnum.TELEFONO.ordinal()] = new Contacto(TipoContactoEnum.TELEFONO, telefono);
        if(whatsapp != null) contactos[TipoContactoEnum.WHATSAPP.ordinal()] = new Contacto(TipoContactoEnum.WHATSAPP, whatsapp);
        this.setContatoPreferido(contactos, tipoContactoPreferido);
        return contactos;
    }
    private void setContatoPreferido(Contacto[] contactos, String tipoContactoPreferido) {
        if (tipoContactoPreferido == null || tipoContactoPreferido.trim().isEmpty()) {
            if (contactos[TipoContactoEnum.MAIL.ordinal()] != null) {
                contactos[TipoContactoEnum.MAIL.ordinal()].setPreferido(true);
            }
            return;
        }
        TipoContactoEnum contactoPreferido = this.parseContactoPreferido(tipoContactoPreferido);
        if(contactos[contactoPreferido.ordinal()] == null) throw new ConflictException("Se listó el TipoContactoPreferido como " + tipoContactoPreferido + " pero el contacto es nulo");
        contactos[contactoPreferido.ordinal()].setPreferido(true);
    }
    private TipoContactoEnum parseContactoPreferido(String tipoContactoPreferido) {
        try {
            return TipoContactoEnum.valueOf(tipoContactoPreferido.toUpperCase().trim());
        } catch (IllegalArgumentException e){
            throw new ConflictException("El contacto Preferido debe ser o MAIL, o TELEFONO, o WHATSAPP");
        }
    }
}
