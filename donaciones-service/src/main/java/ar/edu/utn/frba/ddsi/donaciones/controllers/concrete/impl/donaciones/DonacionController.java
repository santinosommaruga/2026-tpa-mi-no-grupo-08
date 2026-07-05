package ar.edu.utn.frba.ddsi.donaciones.controllers.concrete.impl.donaciones;

import ar.edu.utn.frba.ddsi.donaciones.controllers.concrete.GenericCRUDControllerImpl;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.services.concrete.interfaces.DonacionService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/donaciones")
@AllArgsConstructor
public class DonacionController extends GenericCRUDControllerImpl<DonacionService, DonacionRequest, DonacionResponse> {}
