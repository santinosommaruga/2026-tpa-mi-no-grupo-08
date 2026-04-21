package ar.edu.utn.frba.ddsi.notificaciones;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Notificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.NotificadorEmail;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class NotificacionesServiceApplicationTests {

    @Test
    void contextLoads(){
    }

    @Test
    void notificacionSeMarcaComoCompletadaAlEnviar() {
        String destinatario = "test@mail.com";
        String mensaje = "Hola, tu donación fue registrada";

        Notificacion notificacion = new Notificacion(destinatario, mensaje);
        NotificadorEmail notificador = new NotificadorEmail();

        notificador.enviar(notificacion);

        assertThat(notificacion.isCompletada()).isTrue();
    }
}
