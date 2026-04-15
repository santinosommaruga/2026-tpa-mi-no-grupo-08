package ar.edu.utn.frba.ddsi.donaciones.models.entities.donante;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.contacto.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.contacto.TipoContactoEnum;

import java.util.ArrayList;
import java.util.List;

public class DonanteBuilder {
    private String tipo;
    private String nombre;
    private long identificador;
    private List<Contacto> contactos = new ArrayList<>();

    public DonanteBuilder conTipo(String tipo) {
        if(tipo != null) this.tipo = tipo.trim();
        return this;
    }
    public DonanteBuilder conNombre(String nombre) {
        if(nombre != null) this.nombre = nombre.trim();
        return this;
    }
    public DonanteBuilder conIdentificador(String identificador) {
        if(identificador != null) {
            identificador = identificador.replace("-", "").trim();
            this.identificador = Long.parseLong(identificador);
        }
        return this;
    }
    public DonanteBuilder conContactos(TipoContactoEnum tipoContacto, String contacto) {
        if(contacto != null) {
            contacto = contacto.replace("-", "").replace(" ", "").trim();
            this.contactos.add(new Contacto(tipoContacto, contacto));
        }
        return this;
    }
    public Donante build() {
        return new Donante(this.tipo, this.nombre, this.identificador, this.contactos);
    }
}
