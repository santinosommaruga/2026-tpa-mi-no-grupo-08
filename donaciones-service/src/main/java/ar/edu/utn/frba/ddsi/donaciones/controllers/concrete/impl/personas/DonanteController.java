package ar.edu.utn.frba.ddsi.donaciones.controllers.concrete.impl.personas;

import ar.edu.utn.frba.ddsi.donaciones.controllers.concrete.GenericCRUDControllerImpl;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donante.DonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.services.concrete.interfaces.DonanteService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/donantes")
@AllArgsConstructor
public class DonanteController extends GenericCRUDControllerImpl<DonanteService, DonanteRequest, DonanteResponse> {}
