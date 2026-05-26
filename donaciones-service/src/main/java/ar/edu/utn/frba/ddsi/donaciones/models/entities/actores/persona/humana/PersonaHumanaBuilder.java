package ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.humana;

import ar.edu.utn.frba.ddsi.donaciones.exceptions.ConflictException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.TipoContactoEnum;

import java.time.LocalDate;
public class PersonaHumanaBuilder {
    private Long id;
    private String nombreCompleto;
    private long documento;
    private Contacto[] contactos = new Contacto[TipoContactoEnum.values().length];
    private LocalDate fechaNacimiento;
    private Character genero;
    private String direccion;

    public PersonaHumanaBuilder conId(Long id) {
        if(id != null) this.id = id;
        return this;
    }
    public PersonaHumanaBuilder conNombre(String nombreCompleto) {
        if(nombreCompleto != null && !nombreCompleto.isEmpty()) this.nombreCompleto = nombreCompleto.trim();
        return this;
    }
    public PersonaHumanaBuilder conDocumento(Long documento) {
        if(documento != null) this.documento = documento;
        return this;
    }
    public PersonaHumanaBuilder conDocumento(String documento) {
        if(documento != null) this.documento = Long.parseLong(documento.trim());
        return this;
    }

    public PersonaHumanaBuilder conContactoPreferido(String tipoContactoPreferido) {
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
            throw new ConflictException("El contacto Preferido debe ser o MAIL, o TELEFONO, o WHATSAPP");
        }
    }
    public PersonaHumanaBuilder conContacto(TipoContactoEnum tipoContacto, String contacto) {
        if(contacto != null && !contacto.isEmpty()) {
            contacto = contacto.replace("-", "").replace(" ", "");
            this.contactos[tipoContacto.ordinal()] = new Contacto(tipoContacto, contacto);
        }
        return this;
    }
    public PersonaHumanaBuilder conContactos(Contacto[] contactos) {
        if(contactos != null) this.contactos = contactos;
        return this;
    }
    public PersonaHumanaBuilder conFechaNacimiento(String fechaNacimiento) {
        if(fechaNacimiento != null && !fechaNacimiento.isEmpty()) {
            this.fechaNacimiento = LocalDate.parse(fechaNacimiento);
        }
        return this;
    }
    public PersonaHumanaBuilder conFechaNacimiento(LocalDate fechaNacimiento) {
        if(fechaNacimiento != null) {
            this.fechaNacimiento = fechaNacimiento;
        }
        return this;
    }
    public PersonaHumanaBuilder conGenero(Character genero) {
        if(genero != null) {
            this.genero = genero;
        }
        return this;
    }
    public PersonaHumanaBuilder conDireccion(String direccion) {
        if(direccion != null && !direccion.isEmpty()) {
            this.direccion = direccion.trim();
        }
        return this;
    }
    public PersonaHumana build() {
        return new PersonaHumana(id, nombreCompleto, fechaNacimiento, documento, genero, direccion, contactos);
    }

}
