package ar.edu.utn.frba.ddsi.events;

import ar.edu.utn.frba.ddsi.dtos.DonacionEntregadaEvent;
import ar.edu.utn.frba.ddsi.services.DonacionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

// Recalcula misiones y categoría del donante cada vez que logística avisa que se entregó una donación
@Component
public class DonacionEntregadaListener {
  private static final Logger LOGGER = LoggerFactory.getLogger(DonacionEntregadaListener.class);

  private final DonacionService donacionService;

  public DonacionEntregadaListener(DonacionService donacionService) {
    this.donacionService = donacionService;
  }

  // Si tira una excepción se reintenta (spring.rabbitmq.listener.simple.retry) y después va a la cola de errores
  @RabbitListener(queues = "${incentivos.rabbit.queue}")
  public void onDonacionEntregada(DonacionEntregadaEvent evento) {
    LOGGER.info("Donación {} entregada a la entidad {}: recalculando el progreso del donante {}",
        evento.idDonacion(), evento.idEntidadBeneficiaria(), evento.idDonante());
    donacionService.chequearEstadoMisionYCategoria(evento.idDonante());
  }
}
