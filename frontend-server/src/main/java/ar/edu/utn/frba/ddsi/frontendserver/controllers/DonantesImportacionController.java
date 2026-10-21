package ar.edu.utn.frba.ddsi.frontendserver.controllers;

import ar.edu.utn.frba.ddsi.frontendserver.dto.EstadoColaImportacionDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.ImportacionProgresoDTO;
import ar.edu.utn.frba.ddsi.frontendserver.services.DonacionesService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/donantes/importacion")
public class DonantesImportacionController {

    private final DonacionesService donacionesService;

    public DonantesImportacionController(DonacionesService donacionesService) {
        this.donacionesService = donacionesService;
    }

    @PostMapping
    public ResponseEntity<?> importarDonantes(@RequestBody Map<String, Object> request) {
        try {
            var response = donacionesService.importarDonantes(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/cola")
    public ResponseEntity<EstadoColaImportacionDTO> obtenerEstadoCola() {
        try {
            return ResponseEntity.ok(donacionesService.obtenerEstadoColaImportacion());
        } catch (Exception e) {
            return ResponseEntity.ok(new EstadoColaImportacionDTO(null, java.util.List.of(), java.util.List.of()));
        }
    }

    @GetMapping("/progreso")
    public ResponseEntity<ImportacionProgresoDTO> obtenerProgreso(@RequestParam(required = false) String path) {
        try {
            ImportacionProgresoDTO progreso = donacionesService.obtenerProgresoImportacion(path);
            return ResponseEntity.ok(progreso);
        } catch (Exception e) {
            return ResponseEntity.ok(new ImportacionProgresoDTO(path, 0L, 0L, 0, "NO_INICIADO"));
        }
    }
}
