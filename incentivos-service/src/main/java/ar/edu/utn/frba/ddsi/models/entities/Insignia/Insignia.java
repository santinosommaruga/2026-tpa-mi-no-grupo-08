package ar.edu.utn.frba.ddsi.models.entities.Insignia;

import lombok.Data;

import java.util.UUID;

@Data
public class Insignia {
    private Long id;
    private String nombre;
    private String imagen;
    private String textoDescriptivo;


    public Insignia(Long id, String nombre, String imagen, String textoDescriptivo) {
        this.id = id;
        this.nombre = nombre;
        this.imagen = imagen;
        this.textoDescriptivo = textoDescriptivo;
    }
}
