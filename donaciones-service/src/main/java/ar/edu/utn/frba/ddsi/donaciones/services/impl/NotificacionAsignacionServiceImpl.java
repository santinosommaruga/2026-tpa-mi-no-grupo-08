package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.notificacion.NotificacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.events.NotificacionPublisher;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.notificaciones.MedioNotificacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.contacto.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.notificaciones.TipoNotificacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.Representante;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.DonanteRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.RepresentanteRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.NotificacionAsignacionService;
import org.springframework.stereotype.Service;

@Service
public class NotificacionAsignacionServiceImpl implements NotificacionAsignacionService {

  private final NotificacionPublisher notificacionPublisher;
  private final DonanteRepository donanteRepository;
  private final RepresentanteRepository representanteRepository;

  public NotificacionAsignacionServiceImpl(NotificacionPublisher notificacionPublisher,
                                           DonanteRepository donanteRepository,
                                           RepresentanteRepository representanteRepository) {
    this.notificacionPublisher = notificacionPublisher;
    this.donanteRepository = donanteRepository;
    this.representanteRepository = representanteRepository;
  }

  @Override
  public void notificarEntidad(Donacion donacion, EntidadBeneficiaria entidad) {
    Long representanteId = entidad.getRepresentantes().stream()
        .map(Representante::getId)
        .findFirst()
        .orElseThrow(() -> new RuntimeException("La entidad no tiene representantes"));
    Representante representante = representanteRepository.findByID(representanteId);
    // TODO: Dejá esta versión con el stream, porque ahora es un List<Contacto> y sino no lo puedo meter en el ORM
    Contacto contacto = representante.getContactos()
        .stream()
        .filter(c -> c != null && c.isPreferido())
        .findFirst()
        .orElseGet(() -> representante.getContactos()
            .stream()
            .filter(c -> c != null)
            .findFirst()
            .orElseThrow(() -> new RuntimeException("El representante no tiene contactos")));
    notificacionPublisher.publicar(new NotificacionRequest(
        contacto.getContacto(),
        "Se le asignó una donación: " + donacion.getDescripcion(),
        obtenerMedio(contacto),
        TipoNotificacion.DONACION_RECIBIDA
    ));
  }

  @Override
  public void notificarDonante(Donacion donacion, EntidadBeneficiaria entidad) {
    Donante donante = donanteRepository.findByID(donacion.getDonante().getId());
    // TODO: Dejá esta versión con el stream, porque ahora es un List<Contacto> y sino no lo puedo meter en el ORM
    Contacto contacto = donante.getContactos()
        .stream()
        .filter(c -> c != null && c.isPreferido())
        .findFirst()
        .orElseGet(() -> donante.getContactos()
            .stream()
            .filter(c -> c != null)
            .findFirst()
            .orElseThrow(() -> new RuntimeException("El donante no tiene contactos")));
    notificacionPublisher.publicar(new NotificacionRequest(
        contacto.getContacto(),
        "Tu donación fue asignada a " + entidad.getRazonSocial(),
        obtenerMedio(contacto),
        TipoNotificacion.DONACION_RECIBIDA
    ));
  }

  private MedioNotificacion obtenerMedio(Contacto contacto) {
    return switch (contacto.getTipoContactoEnum()) {
      case MAIL -> MedioNotificacion.EMAIL;
      case TELEFONO -> MedioNotificacion.SMS;
      case WHATSAPP -> MedioNotificacion.WHATSAPP;
    };
  }
}

//falta el metodo contactar en contacto, agregar despues.