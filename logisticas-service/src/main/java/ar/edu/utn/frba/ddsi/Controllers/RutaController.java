package ar.edu.utn.frba.ddsi.Controllers;

import ar.edu.utn.frba.ddsi.DTOs.RutaDTO;
import ar.edu.utn.frba.ddsi.Services.RutaService;
import ar.edu.utn.frba.ddsi.Services.impl.RutaServiceImpl;
import ar.edu.utn.frba.ddsi.models.entities.Ruta.Ruta;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/logisticas-service/rutas")
public class RutaController {

    private final RutaService rutaService;

    public RutaController(RutaServiceImpl rutaService){
        this.rutaService = rutaService;
    }

    @GetMapping("")
    public List<RutaDTO> traerRutas(){
        return rutaService.traerRutas().stream().map(ruta -> toDTO(ruta)).toList();
    }

    @GetMapping("/{id}")
    public RutaDTO traerRuta(@PathVariable long id){
        return rutaService.traerRuta(id);
    }

    @PostMapping("")
    public ResponseEntity<RutaDTO> crearRuta(@RequestBody RutaDTO rutaDTO){
//        Ruta ruta = new Ruta(RutaDTO);
//         rutaService.crearRuta(ruta);

        return ResponseEntity.status(HttpStatus.CREATED).body(rutaDTO);
    }

    @PutMapping("/{id}")
    public ResponseEntity<RutaDTO> modificarRuta(@PathVariable long id, @RequestBody RutaDTO rutaDTO){
       rutaService.modificarRuta(id, rutaDTO);

        return ResponseEntity.status(HttpStatus.ACCEPTED).body(rutaDTO);
    }

    @PostMapping("/{id}/inicio")
    public void iniciarRuta(@PathVariable long id, @RequestBody RutaDTO rutaDTO){
        rutaService.iniciarRuta(id, rutaDTO);
    }

    //FUNCIONES AUXILIARES
    public RutaDTO toDTO(Ruta ruta){
        return new RutaDTO(ruta.getOrigen(),
                           ruta.getDestino(),
                           ruta.getIndicaciones());
    }

}
