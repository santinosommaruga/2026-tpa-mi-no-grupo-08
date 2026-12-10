package ar.edu.utn.frba.ddsi.Controllers;

import ar.edu.utn.frba.ddsi.DTOs.HojaDeRutaDTO;
import ar.edu.utn.frba.ddsi.DTOs.NoRecibidaRequest;
import ar.edu.utn.frba.ddsi.Services.ChoferService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/logisticas-service/choferes")
public class ChoferController {

    private final ChoferService choferService;

    public ChoferController(ChoferService choferService) {
        this.choferService = choferService;
    }

    @GetMapping("/{idChofer}/ruta")
    public HojaDeRutaDTO hojaDeRuta(@PathVariable Long idChofer) {
        return choferService.hojaDeRuta(idChofer);
    }

    // Flujo de error 3: el chofer informa desde el destino que la entrega no se pudo concretar
    @PostMapping("/{idChofer}/entregas/{idEntrega}/fallida")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void registrarEntregaFallida(@PathVariable Long idChofer, @PathVariable String idEntrega,
                                        @RequestBody NoRecibidaRequest request) {
        choferService.registrarEntregaFallida(idChofer, idEntrega, request.motivo());
    }
}