package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.logistica.DonacionAsignadaEvent;
import ar.edu.utn.frba.ddsi.donaciones.dto.logistica.DonacionAsignadaEvent.ContactoEvento;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.contacto.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.contacto.TipoContactoEnum;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.Dimensiones;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.PropuestaAsignacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.TipoEstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.Representante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.solicitudes.Solicitud;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.DonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.DonacionSegmentadaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.NecesidadRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.PropuestaAsignacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.BienService;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.DonacionSegmentadaService;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.DonanteService;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.ItemDonacionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.context.ApplicationEventPublisher;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DonacionServiceImplAsignacionTest {

    @Mock
    private DonanteService donanteService;
    @Mock
    private DonacionSegmentadaService donacionSegmentadaService;
    @Mock
    private BienService bienService;
    @Mock
    private ItemDonacionService itemDonacionService;
    @Mock
    private DonacionRepository donacionRepository;
    @Mock
    private DonacionSegmentadaRepository donacionSegmentadaRepository;
    @Mock
    private NecesidadRepository necesidadRepository;
    @Mock
    private PropuestaAsignacionRepository propuestaAsignacionRepository;
    @Mock
    private ApplicationEventPublisher eventPublisher;

    private DonacionServiceImpl servicio;
    private DonacionSegmentada donacion;

    @BeforeEach
    void setUp() {
        servicio = new DonacionServiceImpl(donanteService, donacionSegmentadaService, bienService, itemDonacionService,
                donacionRepository, donacionSegmentadaRepository, necesidadRepository, propuestaAsignacionRepository,
                List.of(), eventPublisher);

        Donante donante = new Donante();
        donante.setId(5L);
        donante.setNombreORazonSocial("Panadería La Espiga");
        donante.setContactos(List.of(new Contacto(TipoContactoEnum.MAIL, "donante@mail.com", true)));

        donacion = new DonacionSegmentada();
        donacion.setId(77L);
        donacion.setDonante(donante);
        donacion.setEstadoActual(TipoEstadoDonacion.EN_DEPOSITO);
        donacion.setPeso(12.5);
        donacion.setDimensiones(new Dimensiones(0.4, 0.5, 0.6));
    }

    private EntidadBeneficiaria comedor() {
        Representante representante = new Representante();
        representante.setNombre("Marta");
        representante.setContactos(List.of(new Contacto(TipoContactoEnum.MAIL, "comedor@mail.com", true)));
        EntidadBeneficiaria entidad = new EntidadBeneficiaria();
        entidad.setId(2L);
        entidad.setRazonSocial("Hogar de Niños San Martín");
        entidad.setDireccion("Av. San Martín 1820, San Martín");
        entidad.setTelefono("011-4755-5678");
        entidad.setLatitud(-34.5789);
        entidad.setLongitud(-58.532);
        entidad.setRepresentantes(List.of(representante));
        return entidad;
    }

    private void hayUnaPropuestaPara(EntidadBeneficiaria entidad) {
        Solicitud solicitud = new Solicitud();
        solicitud.setEntidadSolicitante(entidad);
        Necesidad necesidad = new Necesidad();
        necesidad.setSolicitud(solicitud);
        PropuestaAsignacion propuesta = new PropuestaAsignacion();
        propuesta.setId(1L);
        propuesta.setDonacion(donacion);
        propuesta.setNecesidad(necesidad);
        when(propuestaAsignacionRepository.findByID(1L)).thenReturn(propuesta);
    }

    private DonacionAsignadaEvent eventoPublicado() {
        ArgumentCaptor<DonacionAsignadaEvent> evento = ArgumentCaptor.forClass(DonacionAsignadaEvent.class);
        verify(eventPublisher).publishEvent(evento.capture());
        return evento.getValue();
    }

    @Test
    void alConfirmarLaAsignacionSeAvisaALogisticaConLoQueNecesitaParaLaEntrega() {
        hayUnaPropuestaPara(comedor());

        servicio.asignarDonacionDePropuesta(1L);

        DonacionAsignadaEvent evento = eventoPublicado();
        assertThat(donacion.getEstadoActual()).isEqualTo(TipoEstadoDonacion.ASIGNADA);
        assertThat(evento.idDonacion()).isEqualTo(77L);
        assertThat(evento.peso()).isEqualTo(12.5);
        assertThat(evento.dimensiones().profundidad()).isEqualTo(0.6);
        assertThat(evento.idDonante()).isEqualTo(5L);
        assertThat(evento.contactosDonante()).containsExactly(new ContactoEvento("donante@mail.com", "EMAIL", true));
        assertThat(evento.idEntidadBeneficiaria()).isEqualTo(2L);
        assertThat(evento.direccion()).isEqualTo("Av. San Martín 1820, San Martín");
        assertThat(evento.latitud()).isEqualTo(-34.5789);
        assertThat(evento.contactosEntidad()).containsExactly(
                new ContactoEvento("comedor@mail.com", "EMAIL", true),
                new ContactoEvento("011-4755-5678", "SMS", false));
    }

    @Test
    void elMensajeViajaConLosNombresDeCamposQueEsperaLogistica() {
        hayUnaPropuestaPara(comedor());
        servicio.asignarDonacionDePropuesta(1L);

        byte[] cuerpo = new JacksonJsonMessageConverter().toMessage(eventoPublicado(), new MessageProperties()).getBody();
        String json = new String(cuerpo, StandardCharsets.UTF_8);

        assertThat(json).contains("\"idDonacion\":77", "\"peso\":12.5", "\"dimensiones\":{\"alto\":0.4,\"ancho\":0.5,\"profundidad\":0.6}",
                "\"idDonante\":5", "\"nombreDonante\":\"Panadería La Espiga\"", "\"contactosDonante\":[{\"valor\":\"donante@mail.com\",\"tipo\":\"EMAIL\",\"preferido\":true}]",
                "\"idEntidadBeneficiaria\":2", "\"latitud\":-34.5789", "\"longitud\":-58.532", "\"contactosEntidad\":[");
    }
}