package ar.edu.utn.frba.ddsi.events;

import ar.edu.utn.frba.ddsi.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.exceptions.ServicioNoDisponibleException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.support.ListenerExecutionFailedException;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ReintentoConEsperaRecovererTest {
    private RabbitTemplate rabbitTemplate;
    private ReintentoConEsperaRecoverer recoverer;

    @BeforeEach
    void setUp() {
        rabbitTemplate = mock(RabbitTemplate.class);
        recoverer = new ReintentoConEsperaRecoverer(rabbitTemplate, "cola.espera", "incentivos.exchange", "donacion.entregada.dlq", 3);
    }

    private Message mensaje(Integer reintentosPrevios) {
        MessageProperties props = new MessageProperties();
        if (reintentosPrevios != null) props.setHeader(ReintentoConEsperaRecoverer.HEADER_REINTENTOS, reintentosPrevios);
        return new Message("{\"idDonante\":7}".getBytes(StandardCharsets.UTF_8), props);
    }

    // Así llega la excepción al recuperador: envuelta por el contenedor del listener
    private Throwable falla(Throwable causa) {
        return new ListenerExecutionFailedException("falló el listener", causa);
    }

    @Test
    void siDonacionesEstaCaidoElMensajeVaALaColaDeEspera() {
        Message m = mensaje(null);

        recoverer.recover(m, falla(new ServicioNoDisponibleException("donaciones", new RuntimeException("timeout"))));

        verify(rabbitTemplate).send("", "cola.espera", m);
        assertEquals(1, (Integer) m.getMessageProperties().getHeader(ReintentoConEsperaRecoverer.HEADER_REINTENTOS));
    }

    @Test
    void cadaVueltaPorLaEsperaSumaUnReintento() {
        Message m = mensaje(2);

        recoverer.recover(m, falla(new ServicioNoDisponibleException("donaciones", null)));

        verify(rabbitTemplate).send("", "cola.espera", m);
        assertEquals(3, (Integer) m.getMessageProperties().getHeader(ReintentoConEsperaRecoverer.HEADER_REINTENTOS));
    }

    @Test
    void pasadoElMaximoDeReintentosVaALaColaDeErrores() {
        Message m = mensaje(3);

        recoverer.recover(m, falla(new ServicioNoDisponibleException("donaciones", null)));

        verify(rabbitTemplate).send("incentivos.exchange", "donacion.entregada.dlq", m);
        verify(rabbitTemplate, never()).send(eq(""), any(String.class), any(Message.class));
    }

    @Test
    void unErrorDefinitivoVaDirectoALaColaDeErrores() {
        Message m = mensaje(null);

        recoverer.recover(m, falla(new ResourceNotFoundException("No se encontró el donante 7")));

        verify(rabbitTemplate).send("incentivos.exchange", "donacion.entregada.dlq", m);
        verify(rabbitTemplate, never()).send(eq(""), any(String.class), any(Message.class));
    }
}
