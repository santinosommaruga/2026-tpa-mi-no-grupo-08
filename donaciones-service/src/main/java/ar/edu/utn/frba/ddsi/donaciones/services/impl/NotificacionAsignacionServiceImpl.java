package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.notificacion.NotificacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.events.NotificacionPublisher;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.notificaciones.MedioNotificacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.contacto.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.notificaciones.TipoNotificacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.Representante;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.DonanteRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.RepresentanteRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.NotificacionAsignacionService;
import org.springframework.stereotype.Service;
import java.util.stream.Collectors;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import java.util.List;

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
  public void validarContactos(DonacionSegmentada donacion, EntidadBeneficiaria entidad) {
    elegirContactoEntidad(entidad);
    elegirContactoDonante(donacion);
  }

  @Override
  public void notificarEntidad(DonacionSegmentada donacion, EntidadBeneficiaria entidad) {
    Contacto contacto = elegirContactoEntidad(entidad);
    String detalleBienes = construirDetalleBienes(donacion);

    String mensaje = String.format("Se le asignó una donación con los siguientes ítems: %s.", detalleBienes);

    notificacionPublisher.publicar(new NotificacionRequest(
        contacto.getContacto(),
        mensaje,
        obtenerMedio(contacto),
        TipoNotificacion.DONACION_RECIBIDA
    ));
  }

  @Override
  public void notificarDonante(DonacionSegmentada donacion, EntidadBeneficiaria entidad) {
    Contacto contacto = elegirContactoDonante(donacion);
    notificacionPublisher.publicar(new NotificacionRequest(
        contacto.getContacto(),
        "Tu donación fue asignada a " + entidad.getRazonSocial(),
        obtenerMedio(contacto),
        TipoNotificacion.DONACION_RECIBIDA
    ));
  }

  /**
   * Contacto al que se avisa a la entidad: el del primer representante que tenga alguno
   * (prefiriendo el marcado como preferido). Si la entidad no tiene representantes o ninguno
   * tiene contactos, no se puede asignar la donación y se informa con un error de negocio (400).
   */
  private Contacto elegirContactoEntidad(EntidadBeneficiaria entidad) {
    String nombreEntidad = entidad != null ? entidad.getRazonSocial() : "la entidad";
    if (entidad == null || entidad.getRepresentantes() == null || entidad.getRepresentantes().isEmpty()) {
      throw new BusinessException("No se puede asignar la donación: la entidad " + nombreEntidad
          + " no tiene representantes cargados. Cargá un representante con al menos un contacto.");
    }
    List<Contacto> contactos = entidad.getRepresentantes().stream()
        .map(Representante::getId)
        .map(id -> representanteRepository.findByID(id))
        .filter(representante -> representante != null && representante.getContactos() != null)
        .flatMap(representante -> representante.getContactos().stream())
        .filter(c -> c != null)
        .toList();
    return elegirPreferido(contactos, "No se puede asignar la donación: la entidad " + nombreEntidad
        + " no tiene contactos cargados. Cargá al menos un contacto para poder avisarle.");
  }

  private Contacto elegirContactoDonante(DonacionSegmentada donacion) {
    Donante donante = donacion.getDonante() != null ? donanteRepository.findByID(donacion.getDonante().getId()) : null;
    if (donante == null || donante.getContactos() == null) {
      throw new BusinessException("No se puede asignar la donación: el donante no tiene contactos cargados.");
    }
    List<Contacto> contactos = donante.getContactos().stream().filter(c -> c != null).toList();
    return elegirPreferido(contactos, "No se puede asignar la donación: el donante no tiene contactos cargados.");
  }

  private Contacto elegirPreferido(List<Contacto> contactos, String mensajeSiVacio) {
    if (contactos.isEmpty()) {
      throw new BusinessException(mensajeSiVacio);
    }
    return contactos.stream().filter(Contacto::isPreferido).findFirst().orElse(contactos.get(0));
  }

  private MedioNotificacion obtenerMedio(Contacto contacto) {
    return switch (contacto.getTipoContactoEnum()) {
      case MAIL -> MedioNotificacion.EMAIL;
      case TELEFONO -> MedioNotificacion.SMS;
      case WHATSAPP -> MedioNotificacion.WHATSAPP;
    };
  }

  private String construirDetalleBienes(DonacionSegmentada donacion) {
    if (donacion.getItemsADonar() == null || donacion.getItemsADonar().isEmpty()) {
      return String.format("%.2f %s de donación", donacion.getCantidad(), donacion.getUnidad());
    }

    String nombres = donacion.getItemsADonar().stream()
        .filter(item -> item != null && item.getBien() != null)
        .map(item -> item.getBien().getDescripcion())
        .filter(desc -> desc != null && !desc.isBlank())
        .distinct()
        .collect(Collectors.joining(", "));

    return String.format("%s (Total: %.2f %s)", nombres, donacion.getCantidad(), donacion.getUnidad());
  }
}

//falta el metodo contactar en contacto, agregar despues.