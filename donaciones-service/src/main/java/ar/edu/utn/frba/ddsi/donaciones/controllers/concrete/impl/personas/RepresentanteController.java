package ar.edu.utn.frba.ddsi.donaciones.controllers.concrete.impl.personas;

import ar.edu.utn.frba.ddsi.donaciones.controllers.concrete.GenericCRUDControllerImpl;
import ar.edu.utn.frba.ddsi.donaciones.dto.representante.RepresentanteRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.representante.RepresentanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.services.concrete.interfaces.RepresentanteService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/representantes")
@AllArgsConstructor
public class RepresentanteController extends GenericCRUDControllerImpl<RepresentanteService, RepresentanteRequest, RepresentanteResponse> {}
