package ar.edu.utn.frba.ddsi.donaciones.utils;

import ar.edu.utn.frba.ddsi.donaciones.exceptions.ConflictException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.contacto.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.contacto.TipoContactoEnum;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Component
public class ContactoHandler {
    public List<Contacto> getContactosOrThrow(String tipoContactoPreferido, String mail, String telefono, String whatsapp) {
        List<Contacto> contactos = new ArrayList<>();

        if (mail != null && !mail.isBlank()) {
            contactos.add(new Contacto(TipoContactoEnum.MAIL, mail.trim()));
        }
        if (telefono != null && !telefono.isBlank()) {
            contactos.add(new Contacto(TipoContactoEnum.TELEFONO, telefono.trim()));
        }
        if (whatsapp != null && !whatsapp.isBlank()) {
            contactos.add(new Contacto(TipoContactoEnum.WHATSAPP, whatsapp.trim()));
        }

        this.setContactoPreferido(contactos, tipoContactoPreferido);
        return contactos;
    }

    public void setContactoPreferido(List<Contacto> contactos, String tipoContactoPreferido) {
        if (contactos == null || contactos.isEmpty()) return;

        if (tipoContactoPreferido == null || tipoContactoPreferido.isBlank()) {
            contactos.stream()
                    .filter(c -> c.getTipoContactoEnum() == TipoContactoEnum.MAIL)
                    .findFirst()
                    .ifPresent(c -> c.setPreferido(true));
            return;
        }

        TipoContactoEnum tipoBuscado = EnumHandler.getEnumValueOrThrow(TipoContactoEnum.class, tipoContactoPreferido);

        Contacto contactoEncontrado = contactos.stream()
                .filter(c -> c.getTipoContactoEnum() == tipoBuscado)
                .findFirst()
                .orElseThrow(() -> new ConflictException("Se listó el TipoContactoPreferido como " + tipoContactoPreferido + " pero el contacto es nulo"));

        contactoEncontrado.setPreferido(true);
    }

    public String getContactoPreferido(List<Contacto> contactos) {
        if (contactos == null) return "No asignado";

        return contactos.stream()
                .filter(Contacto::isPreferido)
                .map(Contacto::getTipoContactoEnum)
                .map(Enum::name)
                .findFirst()
                .orElse("No asignado");
    }
    public String getContacto(List<Contacto> contactos, TipoContactoEnum tipo) {
        if (contactos == null) return null;

        return contactos.stream()
                .filter(c -> c.getTipoContactoEnum() == tipo)
                .map(Contacto::getContacto)
                .findFirst()
                .orElse(null);
    }
}
