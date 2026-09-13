package ar.edu.utn.frba.ddsi.donaciones.models.entities.contacto;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="Contacto")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Contacto {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String contacto;
    @Enumerated(EnumType.STRING)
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
