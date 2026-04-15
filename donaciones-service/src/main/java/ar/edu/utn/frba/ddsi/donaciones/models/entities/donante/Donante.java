package ar.edu.utn.frba.ddsi.donaciones.models.entities.donante;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.contacto.Contacto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
@Setter
@Getter
@AllArgsConstructor
public class Donante {
    String tipo;
    String nombre;
    long identificador;
    List<Contacto> contactos;

    public List<Contacto> getContactosPreferidos() {
        return contactos.stream().filter(contacto -> contacto.isPreferido()).toList();
    }
}
