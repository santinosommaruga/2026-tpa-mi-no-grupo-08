package ar.edu.utn.frba.ddsi.donaciones.schedulers;

import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.NecesidadService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class NecesidadRecurrenteScheduler {
  private static final Logger log = LoggerFactory.getLogger(NecesidadRecurrenteScheduler.class);

  private final NecesidadService necesidadService;

  public NecesidadRecurrenteScheduler(NecesidadService necesidadService) {
    this.necesidadService = necesidadService;
  }

  @Scheduled(cron = "${necesidades.renovacion.cron:0 0 0 * * *}")
  public void renovarNecesidades() {
    int renovadas = necesidadService.renovarNecesidadesRecurrentes(LocalDate.now());
    if (renovadas > 0) {
      log.info("Se renovaron {} necesidades recurrentes", renovadas);
    }
  }
}