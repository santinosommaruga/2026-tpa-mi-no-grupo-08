package ar.edu.utn.frba.ddsi.controllers;


import ar.edu.utn.frba.ddsi.dtos.MisionCompletadaDTO;
import ar.edu.utn.frba.ddsi.models.entities.Mision.Mision;
import ar.edu.utn.frba.ddsi.services.MisionService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/incentivos-service/misiones")
public class MisionController {
    private final MisionService misionService;

    public MisionController(MisionService misionService) {
        this.misionService = misionService;
    }

    @GetMapping("/{id}")
    public List<MisionCompletadaDTO> obtenerMisionesCompletadas(@PathVariable Long id) {
        return misionService.buscarMisionesCompletadas(id).stream().map(mision -> toDTO(mision)).toList();
    }

    public MisionCompletadaDTO toDTO(Mision mision){
        return new MisionCompletadaDTO(mision.getId(), mision.getInsignia(), mision.getFechaIniciada(), mision.getFechaCompletada());
    }

}
