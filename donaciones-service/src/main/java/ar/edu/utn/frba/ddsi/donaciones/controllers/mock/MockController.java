package ar.edu.utn.frba.ddsi.donaciones.controllers.mock;

import ar.edu.utn.frba.ddsi.donaciones.services.mock.MockService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/mock")
@AllArgsConstructor
public class MockController {

    private final MockService mockService;
    @PostMapping("/populate")
    @ResponseStatus(HttpStatus.CREATED)
    public void popularMock() {
        mockService.mock();
    }
}
