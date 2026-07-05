package ar.edu.utn.frba.ddsi.donaciones.controllers.concrete.impl.solicitudes;

import ar.edu.utn.frba.ddsi.donaciones.controllers.concrete.GenericCRUDControllerImpl;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.services.concrete.interfaces.NecesidadService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/necesidades")
@AllArgsConstructor
public class NecesidadController extends GenericCRUDControllerImpl<NecesidadService, NecesidadRequest, NecesidadResponse> {}
