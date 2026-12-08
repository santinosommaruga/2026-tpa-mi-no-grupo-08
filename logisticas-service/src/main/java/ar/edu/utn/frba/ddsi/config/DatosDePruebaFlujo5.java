package ar.edu.utn.frba.ddsi.config;

import ar.edu.utn.frba.ddsi.DTOs.CamionDTO;
import ar.edu.utn.frba.ddsi.DTOs.CrearEntregaRequest;
import ar.edu.utn.frba.ddsi.DTOs.DimensionesDTO;
import ar.edu.utn.frba.ddsi.Exceptions.RecursoDuplicadoException;
import ar.edu.utn.frba.ddsi.Services.CamionService;
import ar.edu.utn.frba.ddsi.Services.EntregaService;
import ar.edu.utn.frba.ddsi.models.entities.Contacto;
import ar.edu.utn.frba.ddsi.models.entities.TipoContacto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@ConditionalOnProperty(name = "logistica.datos-prueba.habilitados", havingValue = "true")
public class DatosDePruebaFlujo5 implements ApplicationRunner {
    private static final Logger LOGGER = LoggerFactory.getLogger(DatosDePruebaFlujo5.class);

    private final CamionService camionService;
    private final EntregaService entregaService;
    private final String mailEntidad;
    private final String mailDonante;

    public DatosDePruebaFlujo5(CamionService camionService,
                               EntregaService entregaService,
                               @Value("${logistica.datos-prueba.mail-entidad}") String mailEntidad,
                               @Value("${logistica.datos-prueba.mail-donante}") String mailDonante) {
        this.camionService = camionService;
        this.entregaService = entregaService;
        this.mailEntidad = mailEntidad;
        this.mailDonante = mailDonante;
    }

    @Override
    public void run(ApplicationArguments args) {
        cargarCamion(new CamionDTO(null, "AB123CD", 12.0, 2.5, 3500.0, 900L));

        cargarEntrega(new CrearEntregaRequest(501L, 15.0, new DimensionesDTO(0.5, 0.4, 0.3),
                1L, "Molinos Río de la Plata S.A.", contactos(mailDonante),
                1L, "Calle Los Jazmines 340, Belén de Escobar", -34.3480, -58.7910, contactos(mailEntidad)));
        cargarEntrega(new CrearEntregaRequest(502L, 25.0, new DimensionesDTO(0.8, 0.6, 0.4),
                3L, "Carlos Alberto Pérez", contactos(mailDonante),
                2L, "Av. San Martín 1820, San Martín", -34.5789, -58.5320, contactos(mailEntidad)));
        cargarEntrega(new CrearEntregaRequest(503L, 8.0, new DimensionesDTO(0.3, 0.3, 0.2),
                5L, "María Laura Gómez", contactos(mailDonante),
                4L, "Av. Perón 3200, La Matanza", -34.7210, -58.5620, contactos(mailEntidad)));
    }

    private void cargarCamion(CamionDTO camion) {
        try {
            camionService.crearCamion(camion);
            LOGGER.info("Datos de prueba: se cargó el camión {} con el chofer {}", camion.patente(), camion.idChofer());
        } catch (RecursoDuplicadoException e) {
            LOGGER.info("Datos de prueba: no se cargó el camión {} ({})", camion.patente(), e.getMessage());
        }
    }

    private void cargarEntrega(CrearEntregaRequest entrega) {
        try {
            entregaService.crearEntrega(entrega);
            LOGGER.info("Datos de prueba: se cargó la entrega de la donación {}", entrega.idDonacion());
        } catch (RecursoDuplicadoException e) {
            LOGGER.info("Datos de prueba: la donación {} ya tenía su entrega", entrega.idDonacion());
        }
    }

    private List<Contacto> contactos(String mail) {
        return List.of(new Contacto(mail, TipoContacto.EMAIL, true));
    }
}