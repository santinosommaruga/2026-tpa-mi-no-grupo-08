package ar.edu.utn.frba.ddsi.donaciones.controllers.impl.bienes;

import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.BienRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.BienResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.ColeccionBienesResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.tipoBien.BienesSegunTipoBienRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.tipoBien.BienesSegunTipoBienResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionesSegunBienResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.DonacionesSegmentadasSegunBienResponse;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.BienService;
import lombok.AllArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/bienes")
@AllArgsConstructor
public class BienController{
    protected BienService service;

    /*
     * POST
     * */

    @PostMapping
    public BienResponse create(@RequestBody BienRequest request) {
        return service.create(request);
    }

    /*
     * GET
     * */

    @GetMapping
    public ColeccionBienesResponse findAll() {
        return service.findAll();
    }
    @GetMapping("/{idBien}")
    public BienResponse findByID(@PathVariable Long idBien) {
        return service.findByID(idBien);
    }
    @GetMapping("/{idBien}/donaciones")
    public DonacionesSegunBienResponse findDonaciones(@PathVariable Long idBien,
                                                      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
                                                      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {
        return service.findDonaciones(idBien, fechaInicio, fechaFin);
    }
    @GetMapping("/{idBien}/donaciones-segmentadas")
    public DonacionesSegmentadasSegunBienResponse findDonacionesSegmentadas(@PathVariable Long idBien,
                                                                            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
                                                                            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {
        return service.findDonacionesSegmentadas(idBien, fechaInicio, fechaFin);
    }
    @GetMapping("/tipos")
    public BienesSegunTipoBienResponse findByTipoBien(@RequestBody BienesSegunTipoBienRequest request) {
        return service.findByTipoBien(request);
    }
    /*
     * PUT
     * */

    @PutMapping("/{idBien}")
    public BienResponse update(@PathVariable Long idBien, @RequestBody BienRequest request) {
        return service.update(idBien, request);
    }

    /*
     * DELETE
     * */

    @DeleteMapping("/{idBien}")
    public void delete(@PathVariable Long idBien) {
        service.delete(idBien);
    }
}
