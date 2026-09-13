package ar.edu.utn.frba.ddsi.Clients;

import ar.edu.utn.frba.ddsi.DTOs.DonacionResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "donaciones-service", url = "${donaciones-service.url}")
public interface DonacionesClient {
  @GetMapping("/donaciones/{id}")
  DonacionResponse findByID(@PathVariable Long id);
}