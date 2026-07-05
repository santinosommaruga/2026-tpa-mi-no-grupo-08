package ar.edu.utn.frba.ddsi.donaciones.services.concrete.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.bien.subcategoria.SubcategoriaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.bien.subcategoria.SubcategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.services.GenericService;

public interface SubcategoriaService extends GenericService<Subcategoria, SubcategoriaRequest, SubcategoriaResponse> {}
