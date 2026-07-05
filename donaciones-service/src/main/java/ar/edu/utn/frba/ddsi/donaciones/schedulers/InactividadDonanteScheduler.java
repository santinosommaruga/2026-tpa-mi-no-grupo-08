package ar.edu.utn.frba.ddsi.donaciones.schedulers;

import ar.edu.utn.frba.ddsi.donaciones.events.NotificacionPublisher;
//import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete.DonacionRepository;
//import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete.DonanteRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class InactividadDonanteScheduler {

  private final NotificacionPublisher notificacionPublisher;
  //private final DonanteRepository donanteRepository;
  //private final DonacionRepository donacionRepository;

  public InactividadDonanteScheduler(NotificacionPublisher notificacionPublisher)
                                    // ,DonanteRepository donanteRepository,
                                     //DonacionRepository donacionRepository)
                                     {
    this.notificacionPublisher = notificacionPublisher;
    //this.donanteRepository = donanteRepository;
    //this.donacionRepository = donacionRepository;
  }

  @Scheduled(cron = "${inactividad.cron}")
  public void notificarDonantesInactivos() {
    // TODO: completar cuando el dominio esté definido
  }
}