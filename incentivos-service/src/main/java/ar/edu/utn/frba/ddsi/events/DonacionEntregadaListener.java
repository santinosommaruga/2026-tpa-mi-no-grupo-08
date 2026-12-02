package ar.edu.utn.frba.ddsi.events;

import ar.edu.utn.frba.ddsi.dtos.DonacionEntregadaEvent;
import ar.edu.utn.frba.ddsi.services.DonacionService;
import ar.edu.utn.frba.ddsi.services.ImpactoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

// Cada vez que logística avisa que se entregó una donación: se guarda para el panel de impacto
// y se recalculan las misiones y la categoría del donante
@Component
public class DonacionEntregadaListener {
  private static final Logger LOGGER = LoggerFactory.getLogger(DonacionEntregadaListener.class);

  private final DonacionService donacionService;
  private final ImpactoService impactoService;

  public DonacionEntregadaListener(DonacionService donacionService, ImpactoService impactoService) {
    this.donacionService = donacionService;
    this.impactoService = impactoService;
  }

  // Si tira una excepción se reintenta (spring.rabbitmq.listener.simple.retry) y después va a la cola de errores
  @RabbitListener(queues = "${incentivos.rabbit.queue}")
  public void onDonacionEntregada(DonacionEntregadaEvent evento) {
    LOGGER.info("Donación {} entregada a la entidad {}: recalculando el progreso del donante {}",
        evento.idDonacion(), evento.idEntidadBeneficiaria(), evento.idDonante());
    impactoService.registrarEntrega(evento);
    donacionService.chequearEstadoMisionYCategoria(evento.idDonante());
  }
}
