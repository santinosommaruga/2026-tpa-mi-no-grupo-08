package ar.edu.utn.frba.ddsi.models.entities.Entrega;

import ar.edu.utn.frba.ddsi.models.entities.Camion;
import ar.edu.utn.frba.ddsi.models.entities.Chofer;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.Donacion;
import ar.edu.utn.frba.ddsi.models.entities.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.models.entities.Ruta.Ruta;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Entrega {
    private Long id;
    private EstadoEntrega estadoEntrega;
    private Camion camion;
    private Chofer chofer;
    private Donacion donacion;
    private EntidadBeneficiaria entidadBeneficiaria;
    private Ruta ruta;
}
