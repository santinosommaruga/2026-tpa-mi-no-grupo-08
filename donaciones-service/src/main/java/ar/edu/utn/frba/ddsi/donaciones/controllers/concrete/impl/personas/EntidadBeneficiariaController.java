package ar.edu.utn.frba.ddsi.donaciones.controllers.concrete.impl.personas;

import ar.edu.utn.frba.ddsi.donaciones.controllers.concrete.GenericCRUDControllerImpl;
import ar.edu.utn.frba.ddsi.donaciones.dto.beneficiaria.EntidadBeneficiariaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.beneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.donaciones.services.concrete.interfaces.EntidadBeneficiariaService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/entidades-beneficiarias")
@AllArgsConstructor
public class EntidadBeneficiariaController extends GenericCRUDControllerImpl<EntidadBeneficiariaService, EntidadBeneficiariaRequest, EntidadBeneficiariaResponse> {}
