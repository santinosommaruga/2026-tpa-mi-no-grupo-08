package ar.edu.utn.frba.ddsi.donaciones.schedulers;


import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.DonacionSegmentadaService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class DonacionScheduler{
    private final DonacionSegmentadaService donacionSegmentadaService;

    public DonacionScheduler(DonacionSegmentadaService donacionService){
        this.donacionSegmentadaService = donacionService;
    }

    @Scheduled(cron = "0 0 3 * * *")
    public void generarRanking(){
        donacionSegmentadaService.procesoMatchmaking();
    }
}
