package ar.edu.utn.frba.ddsi.frontendserver.controllers;

import ar.edu.utn.frba.ddsi.frontendserver.dto.EntregaMapaDTO;
import ar.edu.utn.frba.ddsi.frontendserver.services.EntregasPublicasService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.stereotype.Controller;

import java.util.List;

// Datos del mapa público de entregas (lo pide mapa-donaciones.html, sin iniciar sesión)
@Controller
public class MapaPublicoController {

  private final EntregasPublicasService entregasPublicasService;

  public MapaPublicoController(EntregasPublicasService entregasPublicasService) {
    this.entregasPublicasService = entregasPublicasService;
  }

  @GetMapping("/mapa-donaciones/datos")
  @ResponseBody
  public List<EntregaMapaDTO> datos() {
    return entregasPublicasService.entregasParaMapa();
  }
}
