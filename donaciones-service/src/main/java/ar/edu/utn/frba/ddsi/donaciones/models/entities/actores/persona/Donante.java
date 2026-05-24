package ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.TipoContactoEnum;
import lombok.Data;

import java.util.Arrays;
import java.util.List;

@Data
public abstract class Donante {
    protected Long id;
    protected String nombre;
    protected Contacto[] mediosDeContacto = new Contacto[TipoContactoEnum.values().length];
    public abstract List<Contacto> contactar();
    public void agregarContactos(Contacto... contactos) {
        Arrays.stream(contactos).toList().forEach(
                contacto ->
                        mediosDeContacto[contacto.getTipoContactoEnum().ordinal()] = contacto
        );
    }
    public void removerContactos(TipoContactoEnum... tipos) {
        Arrays.stream(tipos).toList().forEach(
                tipo ->
                        mediosDeContacto[tipo.ordinal()] = null
        );
    }

}