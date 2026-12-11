package ar.edu.utn.frba.ddsi.config;

import ar.edu.utn.frba.ddsi.DTOs.CrearEntregaRequest;
import ar.edu.utn.frba.ddsi.DTOs.DimensionesDTO;
import ar.edu.utn.frba.ddsi.Exceptions.RecursoDuplicadoException;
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

// Datos de prueba del Flujo 7: entrega parcial (6 sillas para una necesidad de 30)
@Component
@ConditionalOnProperty(name = "logistica.datos-prueba.habilitados", havingValue = "true")
public class DatosDePruebaFlujo7 implements ApplicationRunner {
  private static final Logger LOGGER = LoggerFactory.getLogger(DatosDePruebaFlujo7.class);

  private final EntregaService entregaService;
  private final String mailEntidad;
  private final String mailDonante;

  public DatosDePruebaFlujo7(EntregaService entregaService,
                             @Value("${logistica.datos-prueba.mail-entidad}") String mailEntidad,
                             @Value("${logistica.datos-prueba.mail-donante}") String mailDonante) {
    this.entregaService = entregaService;
    this.mailEntidad = mailEntidad;
    this.mailDonante = mailDonante;
  }

  @Override
  public void run(ApplicationArguments args) {
    try {
      entregaService.crearEntrega(new CrearEntregaRequest(504L, 38.0, new DimensionesDTO(0.8, 0.6, 0.4),
          3L, "Carlos Alberto Pérez", contactos(mailDonante),
          1L, "Calle Los Jazmines 340, Belén de Escobar", -34.3480, -58.7910, contactos(mailEntidad)));
      LOGGER.info("Datos de prueba Flujo 7: se cargó la entrega de la donación 504");
    } catch (RecursoDuplicadoException e) {
      LOGGER.info("Datos de prueba Flujo 7: la donación 504 ya tenía su entrega");
    }
  }

  private List<Contacto> contactos(String mail) {
    return List.of(new Contacto(mail, TipoContacto.EMAIL, true));
  }
}