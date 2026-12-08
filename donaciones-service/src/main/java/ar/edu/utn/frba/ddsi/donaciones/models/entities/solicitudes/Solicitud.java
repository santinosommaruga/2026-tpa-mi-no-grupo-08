package ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.trazabilidad.EstadoSolicitud;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

@Entity
@Table(name = "solicitud")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Solicitud {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate fechaRegistro;

    @Enumerated(EnumType.STRING)
    private TipoSolicitud tipoSolicitud;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "entidad_beneficiaria_id")
    private EntidadBeneficiaria entidadSolicitante;

    @Enumerated(EnumType.STRING)
    private TipoEstadoSolicitud tipoEstadoSolicitud;

    @Enumerated(EnumType.STRING)
    private TipoPlazoSolicitud tipoPlazoSolicitud;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "Solicitud_ID")
    @OrderBy("timestamp ASC")
    private List<EstadoSolicitud> historialEstados = new ArrayList<>();

    public void agregarEstado(EstadoSolicitud estado) {
        this.historialEstados.add(estado);
    }
}
