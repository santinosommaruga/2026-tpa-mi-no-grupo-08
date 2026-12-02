package ar.edu.utn.frba.ddsi.notificaciones.events;

import ar.edu.utn.frba.ddsi.notificaciones.dto.notificacion.NotificacionRequest;
import ar.edu.utn.frba.ddsi.notificaciones.exceptions.EnvioFallidoException;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.MedioNotificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Notificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.adapters.NotificacionAdapter;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.adapters.NotificacionAdapterFactory;
import ar.edu.utn.frba.ddsi.notificaciones.models.repositories.NotificacionRepository;
import ar.edu.utn.frba.ddsi.notificaciones.models.repositories.TemplateNotificacionRepository;
import ar.edu.utn.frba.ddsi.notificaciones.services.NotificacionService;
import ar.edu.utn.frba.ddsi.notificaciones.services.impl.NotificacionServiceImpl;
import com.rabbitmq.client.Channel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ResilienciaNotificacionesTest {
    private static final long TAG = 42L;

    private NotificacionService service;
    private RabbitTemplate rabbitTemplate;
    private Channel channel;
    private NotificacionListener listener;
    private final NotificacionRequest request = new NotificacionRequest("ana@mail.com", "Hola", MedioNotificacion.EMAIL, null);

    @BeforeEach
    void setUp() {
        service = mock(NotificacionService.class);
        rabbitTemplate = mock(RabbitTemplate.class);
        channel = mock(Channel.class);
        listener = new NotificacionListener(service, new ReintentoConEspera(rabbitTemplate, "notificaciones.queue.espera", 3));
    }

    private Message mensaje(Integer reintentosPrevios, Long idNotificacion) {
        MessageProperties props = new MessageProperties();
        if (reintentosPrevios != null) props.setHeader(ReintentoConEspera.HEADER_REINTENTOS, reintentosPrevios);
        if (idNotificacion != null) props.setHeader(ReintentoConEspera.HEADER_NOTIFICACION, idNotificacion);
        return new Message("{}".getBytes(StandardCharsets.UTF_8), props);
    }

    @Test
    void siSeEnviaSeConfirmaElMensaje() throws Exception {
        listener.onNotificacion(request, mensaje(null, null), channel, TAG);

        verify(channel).basicAck(TAG, false);
        verifyNoInteractions(rabbitTemplate);
    }

    @Test
    void siElProveedorFallaVaALaColaDeEsperaConElIdDeLaNotificacion() throws Exception {
        doThrow(new EnvioFallidoException(15L, "SendGrid no respondió")).when(service).enviarDesdeCola(any(), any());
        Message m = mensaje(null, null);

        listener.onNotificacion(request, m, channel, TAG);

        verify(rabbitTemplate).send("", "notificaciones.queue.espera", m);
        verify(channel).basicAck(TAG, false);
        assertEquals(1, (Integer) m.getMessageProperties().getHeader(ReintentoConEspera.HEADER_REINTENTOS));
        assertEquals(15L, (Long) m.getMessageProperties().getHeader(ReintentoConEspera.HEADER_NOTIFICACION));
    }

    @Test
    void elReintentoReusaLaMismaNotificacion() throws Exception {
        listener.onNotificacion(request, mensaje(1, 15L), channel, TAG);

        verify(service).enviarDesdeCola(request, 15L);
    }

    @Test
    void pasadoElMaximoVaALaColaDeErrores() throws Exception {
        doThrow(new EnvioFallidoException(15L, "SendGrid no respondió")).when(service).enviarDesdeCola(any(), any());

        listener.onNotificacion(request, mensaje(3, 15L), channel, TAG);

        verify(channel).basicNack(TAG, false, false);
        verifyNoInteractions(rabbitTemplate);
    }

    @Test
    void unaNotificacionInvalidaVaDirectoALaColaDeErrores() throws Exception {
        doThrow(new IllegalArgumentException("sin medio")).when(service).enviarDesdeCola(any(), any());

        listener.onNotificacion(request, mensaje(null, null), channel, TAG);

        verify(channel).basicNack(TAG, false, false);
        verifyNoInteractions(rabbitTemplate);
    }

    @Test
    void siNoSePuedeDejarEnEsperaVuelveALaColaPrincipalEnVezDePerderse() throws Exception {
        doThrow(new EnvioFallidoException(15L, "SendGrid no respondió")).when(service).enviarDesdeCola(any(), any());
        doThrow(new RuntimeException("RabbitMQ no responde")).when(rabbitTemplate).send(any(String.class), any(String.class), any(Message.class));

        listener.onNotificacion(request, mensaje(null, null), channel, TAG);

        verify(channel).basicNack(TAG, false, true);
        verify(channel, never()).basicAck(anyLong(), anyBoolean());
    }

    @Test
    void enviarDesdeColaTiraExcepcionSiElProveedorFallaYEnviarPorHttpNo() {
        NotificacionRepository repo = mock(NotificacionRepository.class);
        TemplateNotificacionRepository templates = mock(TemplateNotificacionRepository.class);
        NotificacionAdapterFactory factory = mock(NotificacionAdapterFactory.class);
        NotificacionAdapter adapter = mock(NotificacionAdapter.class);
        when(templates.findByTipo(any())).thenReturn(Optional.empty());
        when(factory.create(any())).thenReturn(adapter);
        doAnswer(inv -> { ((Notificacion) inv.getArgument(0)).marcarComoFallida("SendGrid caído"); return null; })
                .when(adapter).enviar(any());
        NotificacionServiceImpl impl = new NotificacionServiceImpl(factory, repo, templates);
        NotificacionRequest pedido = new NotificacionRequest("ana@mail.com", "Hola", MedioNotificacion.EMAIL, null);

        assertThrows(EnvioFallidoException.class, () -> impl.enviarDesdeCola(pedido, null));
        assertDoesNotThrow(() -> impl.enviar(pedido));
    }
}
