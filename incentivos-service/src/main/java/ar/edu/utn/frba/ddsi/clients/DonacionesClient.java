package ar.edu.utn.frba.ddsi.clients;

import ar.edu.utn.frba.ddsi.clients.dto.DonacionesSegmentadasRemotasDTO;
import ar.edu.utn.frba.ddsi.clients.dto.SubcategoriaRemotaDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "donaciones-service", url = "${donaciones-service.url}")
public interface DonacionesClient {

    @GetMapping("/donantes/{idDonante}/donaciones/segmentadas")
    DonacionesSegmentadasRemotasDTO obtenerDonacionesPorDonante(@PathVariable("idDonante") Long idDonante);

    @GetMapping("/subcategorias/{idSubcategoria}")
    SubcategoriaRemotaDTO obtenerSubcategoria(@PathVariable("idSubcategoria") Long idSubcategoria);
}
