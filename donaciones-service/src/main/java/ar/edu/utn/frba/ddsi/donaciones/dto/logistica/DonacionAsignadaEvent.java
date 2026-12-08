package ar.edu.utn.frba.ddsi.donaciones.dto.logistica;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.contacto.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.Dimensiones;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public record DonacionAsignadaEvent(
        Long idDonacion,
        Double peso,
        DimensionesEvento dimensiones,
        Long idDonante,
        String nombreDonante,
        List<ContactoEvento> contactosDonante,
        Long idEntidadBeneficiaria,
        String direccion,
        Double latitud,
        Double longitud,
        List<ContactoEvento> contactosEntidad
) {

    public record DimensionesEvento(Double alto, Double ancho, Double profundidad) {}

    public record ContactoEvento(String valor, String tipo, boolean preferido) {}

    public static DonacionAsignadaEvent de(DonacionSegmentada donacion, EntidadBeneficiaria entidad) {
        Donante donante = donacion.getDonante();
        Dimensiones dimensiones = donacion.getDimensiones();
        return new DonacionAsignadaEvent(
                donacion.getId(),
                donacion.getPeso(),
                dimensiones == null ? null : new DimensionesEvento(dimensiones.getAlto(), dimensiones.getAncho(), dimensiones.getProfundidad()),
                donante == null ? null : donante.getId(),
                donante == null ? null : donante.getNombreORazonSocial(),
                donante == null ? List.of() : convertir(donante.getContactos()),
                entidad == null ? null : entidad.getId(),
                entidad == null ? null : entidad.getDireccion(),
                entidad == null ? null : entidad.getLatitud(),
                entidad == null ? null : entidad.getLongitud(),
                contactosDeLaEntidad(entidad)
        );
    }

    private static List<ContactoEvento> contactosDeLaEntidad(EntidadBeneficiaria entidad) {
        List<ContactoEvento> contactos = new ArrayList<>();
        if (entidad == null) {
            return contactos;
        }
        if (entidad.getRepresentantes() != null) {
            entidad.getRepresentantes().stream()
                    .filter(Objects::nonNull)
                    .forEach(representante -> contactos.addAll(convertir(representante.getContactos())));
        }
        if (entidad.getTelefono() != null && !entidad.getTelefono().isBlank()) {
            contactos.add(new ContactoEvento(entidad.getTelefono(), "SMS", false));
        }
        return contactos;
    }

    private static List<ContactoEvento> convertir(List<Contacto> contactos) {
        if (contactos == null) {
            return List.of();
        }
        return contactos.stream()
                .filter(contacto -> contacto != null && contacto.getTipoContactoEnum() != null)
                .map(contacto -> new ContactoEvento(contacto.getContacto(), tipo(contacto), contacto.isPreferido()))
                .toList();
    }

    private static String tipo(Contacto contacto) {
        return switch (contacto.getTipoContactoEnum()) {
            case MAIL -> "EMAIL";
            case TELEFONO -> "SMS";
            case WHATSAPP -> "WHATSAPP";
        };
    }
}