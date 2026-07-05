package ar.edu.utn.frba.ddsi.donaciones.controllers.concrete.impl.bienes;

import ar.edu.utn.frba.ddsi.donaciones.controllers.concrete.GenericCRUDControllerImpl;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.categoria.CategoriaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.categoria.CategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.services.concrete.interfaces.CategoriaService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/categorias")
@AllArgsConstructor
public class CategoriaController extends GenericCRUDControllerImpl<CategoriaService, CategoriaRequest, CategoriaResponse> {
}
