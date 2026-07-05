package ar.edu.utn.frba.ddsi.clients;

import ar.edu.utn.frba.ddsi.clients.dto.DonacionRemotaDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "donaciones-service", url = "${donaciones-service.url}")
public interface DonacionesClient {

    @GetMapping("/donaciones-service/donantes/{idDonante}/donaciones")
    List<DonacionRemotaDTO> obtenerDonacionesPorDonante(@PathVariable("idDonante") Long idDonante);
}