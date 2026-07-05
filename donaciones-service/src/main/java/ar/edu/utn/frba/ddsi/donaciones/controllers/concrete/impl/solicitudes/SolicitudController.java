package ar.edu.utn.frba.ddsi.donaciones.controllers.concrete.impl.solicitudes;

import ar.edu.utn.frba.ddsi.donaciones.controllers.concrete.GenericCRUDControllerImpl;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.SolicitudRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.solicitudes.SolicitudResponse;
import ar.edu.utn.frba.ddsi.donaciones.services.concrete.interfaces.SolicitudService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/solicitudes")
@AllArgsConstructor
public class SolicitudController extends GenericCRUDControllerImpl<SolicitudService, SolicitudRequest, SolicitudResponse> {}