package ar.edu.utn.frba.ddsi.donaciones.controllers.concrete.impl.bienes;

import ar.edu.utn.frba.ddsi.donaciones.controllers.concrete.GenericCRUDControllerImpl;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.BienRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.BienResponse;
import ar.edu.utn.frba.ddsi.donaciones.services.concrete.interfaces.BienService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/bienes")
@AllArgsConstructor
public class BienController extends GenericCRUDControllerImpl<BienService, BienRequest, BienResponse> {}
