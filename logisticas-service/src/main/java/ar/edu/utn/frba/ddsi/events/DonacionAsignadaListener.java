package ar.edu.utn.frba.ddsi.events;

import ar.edu.utn.frba.ddsi.DTOs.CrearEntregaRequest;
import ar.edu.utn.frba.ddsi.Exceptions.RecursoDuplicadoException;
import ar.edu.utn.frba.ddsi.Services.EntregaService;
import ar.edu.utn.frba.ddsi.models.entities.Entrega.Entrega;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class DonacionAsignadaListener {
    private static final Logger LOGGER = LoggerFactory.getLogger(DonacionAsignadaListener.class);

    private final EntregaService entregaService;

    public DonacionAsignadaListener(EntregaService entregaService) {
        this.entregaService = entregaService;
    }

    @RabbitListener(queues = "${logistica.rabbit.queue}")
    public void onDonacionAsignada(CrearEntregaRequest evento) {
        try {
            Entrega entrega = entregaService.crearEntrega(evento);
            LOGGER.info("Donación {} asignada a la entidad {}: queda la entrega {} pendiente de planificar",
                    evento.idDonacion(), evento.idEntidadBeneficiaria(), entrega.getCodigo());
        } catch (RecursoDuplicadoException e) {
            LOGGER.info("La donación {} ya tenía su entrega, se descarta el aviso repetido", evento.idDonacion());
        }
    }
}