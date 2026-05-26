package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.create.CreateDonanteHumanoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.create.CreateDonanteJuridicoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.importacion.ImportacionDonantesRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.importacion.ImportacionDonantesResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.update.UpdateDonanteHumanoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.update.UpdateDonanteJuridicoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.representante.UpdateRepresentantesToDonanteEntidadRequest;
import ar.edu.utn.frba.ddsi.donaciones.services.DonanteService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/donantes")
@AllArgsConstructor
public class DonanteController {
    private final DonanteService donanteService;
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ImportacionDonantesResponse importarDonantes(@RequestBody ImportacionDonantesRequest request) {
        return donanteService.importarDonantes(request);
    }
    @PostMapping("/humano")
    @ResponseStatus(HttpStatus.CREATED)
    public DonanteResponse crearHumano(@RequestBody CreateDonanteHumanoRequest request) {
        return donanteService.crearHumano(request);
    }
    @PostMapping("/juridico")
    @ResponseStatus(HttpStatus.CREATED)
    public DonanteResponse crearJuridico(@RequestBody CreateDonanteJuridicoRequest request) {
        return donanteService.crearJuridico(request);
    }
    @GetMapping
    @ResponseStatus(HttpStatus.FOUND)
    public List<DonanteResponse> findAll(@RequestParam(name = "tipo", required = false) String tipo) {
        return donanteService.findAll(tipo);
    }
    @GetMapping("/{idDonante}")
    @ResponseStatus(HttpStatus.FOUND)
    public DonanteResponse findByID(@PathVariable Long idDonante) {
        return donanteService.findByID(idDonante);
    }
    @PutMapping("/humano/{idDonante}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public DonanteResponse actualizarHumano(@PathVariable Long idDonante, @RequestBody UpdateDonanteHumanoRequest request) {
        return donanteService.actualizarHumano(idDonante, request);
    }
    @PutMapping("/juridico/{idJuridico}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public DonanteResponse actualizarJuridico(@PathVariable Long idJuridico, @RequestBody UpdateDonanteJuridicoRequest request) {
        return donanteService.actualizarJuridico(idJuridico, request);
    }
    @DeleteMapping("/{idDonante}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteDonante(@PathVariable Long idDonante) {
        donanteService.deleteByID(idDonante);
    }
    /*@PutMapping("/juridico/{idJuridico}/representantes")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public DonanteResponse actualizarRepresentantes(@PathVariable Long idJuridico, @RequestBody UpdateRepresentantesToDonanteEntidadRequest request) {
        return donanteService.actualizarRepresentantes(idJuridico, request);
    }*/
}
