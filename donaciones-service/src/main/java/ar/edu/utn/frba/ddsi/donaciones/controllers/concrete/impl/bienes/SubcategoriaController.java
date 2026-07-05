package ar.edu.utn.frba.ddsi.donaciones.controllers.concrete.impl.bienes;

import ar.edu.utn.frba.ddsi.donaciones.controllers.concrete.GenericCRUDControllerImpl;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.subcategoria.SubcategoriaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.subcategoria.SubcategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.services.concrete.interfaces.SubcategoriaService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/subcategorias")
@AllArgsConstructor
public class SubcategoriaController extends GenericCRUDControllerImpl<SubcategoriaService, SubcategoriaRequest, SubcategoriaResponse> {}
