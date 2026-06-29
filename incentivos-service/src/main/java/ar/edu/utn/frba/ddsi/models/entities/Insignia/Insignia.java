package ar.edu.utn.frba.ddsi.models.entities.Insignia;

import lombok.Data;

import java.util.UUID;

@Data
public class Insignia {
    private Long id;
    private String nombre;
    private String imagen;
    private String textoDescriptivo;


}
