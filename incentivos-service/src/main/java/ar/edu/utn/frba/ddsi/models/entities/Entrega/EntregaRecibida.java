package ar.edu.utn.frba.ddsi.models.entities.Entrega;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

// Donación que una entidad confirmó haber recibido (llega por RabbitMQ desde logística).
// La clave es la donación: si el mismo aviso llega dos veces se pisa en vez de duplicarse
@Data
@Entity
@Table(name = "entrega_recibida")
@NoArgsConstructor
@AllArgsConstructor
public class EntregaRecibida {
    @Id
    @Column(name = "id_donacion")
    private Long idDonacion;

    @Column(name = "id_donante", nullable = false)
    private Long idDonante;

    @Column(name = "id_entidad_beneficiaria")
    private Long idEntidadBeneficiaria;

    @Column(name = "fecha")
    private LocalDate fecha;
}
