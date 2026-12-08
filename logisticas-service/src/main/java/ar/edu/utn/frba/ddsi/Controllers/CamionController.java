package ar.edu.utn.frba.ddsi.Controllers;

import ar.edu.utn.frba.ddsi.DTOs.CamionDTO;
import ar.edu.utn.frba.ddsi.Services.CamionService;
import ar.edu.utn.frba.ddsi.models.entities.Camion;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/logisticas-service/camiones")
public class CamionController {

    private final CamionService camionService;

    public CamionController(CamionService camionService) {
        this.camionService = camionService;
    }

    @GetMapping
    public List<CamionDTO> obtenerCamiones() {
        return camionService.obtenerCamiones().stream().map(this::toDTO).toList();
    }

    @GetMapping("/{id}")
    public CamionDTO obtenerCamion(@PathVariable String id) {
        return toDTO(camionService.obtenerCamion(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CamionDTO crearCamion(@RequestBody CamionDTO camion) {
        return toDTO(camionService.crearCamion(camion));
    }

    @PutMapping("/{id}")
    public CamionDTO modificarCamion(@PathVariable String id, @RequestBody CamionDTO camion) {
        return toDTO(camionService.modificarCamion(id, camion));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarCamion(@PathVariable String id) {
        camionService.eliminarCamion(id);
    }

    private CamionDTO toDTO(Camion camion) {
        return new CamionDTO(camion.getId(), camion.getPatente(), camion.getCapacidadVolumen(),
                camion.getAltura(), camion.getCapacidadCarga(), camion.getIdChofer());
    }
}
