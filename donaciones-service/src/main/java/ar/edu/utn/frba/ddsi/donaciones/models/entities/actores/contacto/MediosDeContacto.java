package ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@AllArgsConstructor
@Data
public class MediosDeContacto {
    private Contacto[] contactos;

    public List<Contacto> contactar() {
        List<Contacto> todos = Arrays.stream(contactos)
                .filter(Objects::nonNull)
                .toList();

        List<Contacto> preferidos = todos.stream()
                .filter(Contacto::isPreferido)
                .toList();
        return preferidos.isEmpty() ? todos : preferidos;
    }
    public void agregarContactos(Contacto ... contactos) {
        Arrays.stream(contactos).forEach(this::agregarContacto);
    }
    public void agregarContacto(Contacto contacto) {
        if(this.contactos[contacto.tipoContactoEnum.ordinal()] != null) {
            this.actualizarContacto(contacto);
        } else {
            this.contactos[contacto.tipoContactoEnum.ordinal()] = contacto;
        }
    }
    public void removerContactos(TipoContactoEnum ... tiposContactos) {
        Arrays.stream(tiposContactos).forEach(this::removerContacto);
    }
    public void removerContacto(TipoContactoEnum tipoContacto) {
        this.contactos[tipoContacto.ordinal()] = null;
    }

    private void actualizarContacto(Contacto contacto) {
        this.contactos[contacto.tipoContactoEnum.ordinal()].contacto = contacto.contacto;
        this.contactos[contacto.tipoContactoEnum.ordinal()].preferido = contacto.preferido;
    }
}
