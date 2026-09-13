package ar.edu.utn.frba.ddsi.donaciones.schedulers;


import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.DonacionService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class DonacionScheduler{
    private final DonacionService donacionService;

    public DonacionScheduler(DonacionService donacionService){
        this.donacionService = donacionService;
    }

    @Scheduled(cron = "0 0 3 * * *")
    public void generarRanking(){
        donacionService.procesoMatchmaking();
    }
}
