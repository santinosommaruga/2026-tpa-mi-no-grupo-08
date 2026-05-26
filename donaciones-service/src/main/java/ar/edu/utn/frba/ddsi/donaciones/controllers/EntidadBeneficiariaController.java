package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.beneficiaria.CreateEntidadBeneficiariaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.beneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.beneficiaria.UpdateEntidadBeneficiariaRequest;
import ar.edu.utn.frba.ddsi.donaciones.services.EntidadBeneficiariaService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/entidades-beneficiarias")
@AllArgsConstructor
public class EntidadBeneficiariaController {
    private final EntidadBeneficiariaService entidadBeneficiariaService;
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EntidadBeneficiariaResponse crearEntidadBeneficiaria(@RequestBody CreateEntidadBeneficiariaRequest request) {
        return entidadBeneficiariaService.crearEntidadBeneficiaria(request);
    }
    @GetMapping
    @ResponseStatus(HttpStatus.FOUND)
    public List<EntidadBeneficiariaResponse> findAll() {
        return entidadBeneficiariaService.findAll();
    }
    @GetMapping("/{idEntidadBeneficiaria}")
    @ResponseStatus(HttpStatus.FOUND)
    public EntidadBeneficiariaResponse findByID(@PathVariable Long idEntidadBeneficiaria) {
        return entidadBeneficiariaService.findByID(idEntidadBeneficiaria);
    }
    @PutMapping("/{idEntidadBeneficiaria}")
    public EntidadBeneficiariaResponse actualizarEntidadBeneficiaria(@PathVariable Long idEntidadBeneficiaria, @RequestBody UpdateEntidadBeneficiariaRequest request) {
        return entidadBeneficiariaService.actualizarEntidadBeneficiaria(idEntidadBeneficiaria, request);
    }
    @DeleteMapping("/{idEntidadBeneficiaria}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long idEntidadBeneficiaria) {
        entidadBeneficiariaService.deleteByID(idEntidadBeneficiaria);
    }
}
