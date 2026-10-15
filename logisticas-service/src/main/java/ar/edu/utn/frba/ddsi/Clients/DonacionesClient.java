package ar.edu.utn.frba.ddsi.Clients;

import ar.edu.utn.frba.ddsi.DTOs.CambioEstadoDonacionRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "donaciones-service", url = "${donaciones-service.url}")
public interface DonacionesClient {

  @PostMapping("/donaciones/segmentadas/{idDonacionSegmentada}/estado")
  void cambiarEstado(@PathVariable("idDonacionSegmentada") Long idDonacionSegmentada,
                     @RequestBody CambioEstadoDonacionRequest request);
}
