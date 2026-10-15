package ar.edu.utn.frba.ddsi.controllers;


import ar.edu.utn.frba.ddsi.dtos.InsigniaDTO;
import ar.edu.utn.frba.ddsi.dtos.MisionCompletadaDTO;
import ar.edu.utn.frba.ddsi.models.entities.Insignia.Insignia;
import ar.edu.utn.frba.ddsi.models.entities.Mision.Mision;
import ar.edu.utn.frba.ddsi.services.MisionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
        return misionService.buscarMisionesCompletadas(id).stream().map(mision -> misionToDTO(mision)).toList();
    }

    public MisionCompletadaDTO misionToDTO(Mision mision){
        return new MisionCompletadaDTO(mision.getId(), insigniaToDTO(mision.getInsignia()), mision.getFechaIniciada(), mision.getFechaCompletada());
    }

    public InsigniaDTO insigniaToDTO(Insignia insignia){
        if (insignia == null) {
            return null;
        }
        return new InsigniaDTO(insignia.getId(), insignia.getNombre(), insignia.getImagen(), insignia.getTextoDescriptivo());
    }


}
