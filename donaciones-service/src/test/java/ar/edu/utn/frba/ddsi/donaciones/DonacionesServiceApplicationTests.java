package ar.edu.utn.frba.ddsi.donaciones;

import ar.edu.utn.frba.ddsi.donaciones.controllers.TestController;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.client.RestTestClient;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class DonacionesServiceApplicationTests {

    private RestTestClient cliente;
    @Test
    void contextLoads(){
    }
    @Test
    void endpointFunciona() {
        cliente = RestTestClient.bindToController(new TestController()).build();
        assertThat(cliente.get().uri("/test")
                .exchange()
                .expectStatus().isOk());
    }
}
