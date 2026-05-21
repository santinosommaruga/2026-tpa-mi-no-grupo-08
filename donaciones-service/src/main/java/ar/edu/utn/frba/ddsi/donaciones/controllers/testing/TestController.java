package ar.edu.utn.frba.ddsi.donaciones.controllers.testing;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/test")
public class TestController {

    @GetMapping
    public String test() {
        return "Hola desde el Servicio de Donaciones!";
    }
}
