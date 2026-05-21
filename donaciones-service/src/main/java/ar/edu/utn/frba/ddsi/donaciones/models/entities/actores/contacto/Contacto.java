package ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto;

import lombok.Getter;

@Getter
public class Contacto {
    private String contacto;
    private TipoContactoEnum tipoContactoEnum;
    private boolean preferido;

    public Contacto(TipoContactoEnum tipoContactoEnum, String contacto) {
        this(tipoContactoEnum, contacto, tipoContactoEnum == TipoContactoEnum.MAIL);
    }
    public Contacto(TipoContactoEnum tipoContactoEnum, String contacto, boolean preferido) {
        this.contacto = contacto;
        this.tipoContactoEnum = tipoContactoEnum;
        this.preferido = preferido;
    }
}
