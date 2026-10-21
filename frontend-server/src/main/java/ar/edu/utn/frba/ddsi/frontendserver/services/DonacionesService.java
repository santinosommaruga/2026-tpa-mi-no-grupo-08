package ar.edu.utn.frba.ddsi.frontendserver.services;

import ar.edu.utn.frba.ddsi.frontendserver.clients.DonacionesClient;
import ar.edu.utn.frba.ddsi.frontendserver.dto.EstadoColaImportacionDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.ImportacionProgresoDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.BienDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.CategoriaDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.DonacionDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.DonacionForm;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.DonacionSegmentadaDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.DonanteDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.DonanteForm;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.EntidadBeneficiariaDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.NecesidadDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.SubcategoriaDTO;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
public class DonacionesService {
  private final DonacionesClient donacionesClient;

  public DonacionesService(DonacionesClient donacionesClient) {
    this.donacionesClient = donacionesClient;
  }

  // ---- Donante ----
  public Object importarDonantes(Object request) {
    return donacionesClient.importarDonantes(request);
  }

  public EstadoColaImportacionDTO obtenerEstadoColaImportacion() {
    return donacionesClient.obtenerEstadoColaImportacion();
  }

  public ImportacionProgresoDTO obtenerProgresoImportacion(String path) {
    return donacionesClient.obtenerProgresoImportacion(path);
  }
  public DonanteDTO donante(Long idDonante) {
    return donacionesClient.donante(idDonante);
  }

  public List<DonanteDTO> listarDonantes() {
    return donacionesClient.listarDonantes();
  }

  public DonanteDTO registrarDonante(DonanteForm form) {
    boolean esHumano = "HUMANO".equalsIgnoreCase(form.getTipoDonante());

    String nombreORazonSocial = esHumano
        ? (form.getNombre() + " " + form.getApellido()).trim()
        : form.getRazonSocial();

    Long numeroDoc = null;
    if (form.getDocumento() != null && !form.getDocumento().isBlank()) {
      try {
        numeroDoc = Long.parseLong(form.getDocumento().replaceAll("[^0-9]", ""));
      } catch (NumberFormatException ignored) {}
    }

    Map<String, Object> request = Map.of(
        "tipoDonante", esHumano ? "HUMANO" : "JURIDICO",
        "nombreORazonSocial", nombreORazonSocial != null ? nombreORazonSocial : "",
        "numeroDocumentoOCuil", numeroDoc != null ? numeroDoc : 0L,
        "tipoJuridico", form.getTipoJuridico() != null ? form.getTipoJuridico() : "",
        "rubro", form.getRubro() != null ? form.getRubro() : "",
        "genero", form.getGenero() != null && !form.getGenero().isBlank()
            ? form.getGenero().charAt(0) : 'X',
        "direccion", form.getDireccion() != null ? form.getDireccion() : "",
        "tipoContactoPreferido", form.getTipoContactoPreferido() != null
            ? form.getTipoContactoPreferido() : "EMAIL",
        "mail", form.getMail() != null ? form.getMail() : "",
        "telefono", form.getTelefono() != null ? form.getTelefono() : ""
    );

    return donacionesClient.crearDonante(request);
  }

  // ---- Donaciones ----

  public List<DonacionDTO> donacionesDelDonante(Long idDonante) {
    return donacionesClient.donacionesDelDonante(idDonante).donaciones();
  }

  public void registrarDonacion(DonacionForm form) {
    // 1. Crear el bien
    Map<String, Object> bienRequest = Map.of(
        "subcategoriaRequest", Map.of("idSubcategoria", form.getIdSubcategoria()),
        "descripcion", form.getDescripcionBien() != null ? form.getDescripcionBien() : "",
        "tipoBien", form.getFechaVencimiento() != null && !form.getFechaVencimiento().isBlank()
            ? "PERECEDERO" : "NORMAL"
    );
    BienDTO bien = donacionesClient.crearBien(bienRequest);

    // 2. Crear la donación con ese bien
    LocalDate fechaVto = null;
    if (form.getFechaVencimiento() != null && !form.getFechaVencimiento().isBlank()) {
      try { fechaVto = LocalDate.parse(form.getFechaVencimiento()); } catch (Exception ignored) {}
    }

    Map<String, Object> itemRequest = Map.of(
        "idBien", bien.idBien(),
        "cantidad", form.getCantidad() != null ? form.getCantidad() : 1.0,
        "usado", Boolean.TRUE.equals(form.getUsado()),
        "fechaVencimiento", fechaVto != null ? fechaVto.toString() : ""
    );

    Map<String, Object> donacionRequest = Map.of(
        "idDonante", form.getIdDonante(),
        "descripcion", form.getDescripcion() != null ? form.getDescripcion() : "",
        "itemsADonar", List.of(itemRequest)
    );

    donacionesClient.crearDonacion(donacionRequest);
  }

  // ---- Categorías y Subcategorías ----

  public List<CategoriaDTO> categorias() {
    return donacionesClient.categorias();
  }

  public List<SubcategoriaDTO> subcategoriasPorCategoria(Long idCategoria) {
    return donacionesClient.subcategoriasPorCategoria(idCategoria);
  }

  public List<SubcategoriaDTO> todasLasSubcategorias() {
    return donacionesClient.todasLasSubcategorias();
  }

  // ---- Depósito y asignación ----

  public List<DonacionSegmentadaDTO> donacionesEnDeposito() {
    return donacionesClient.donacionesSegmentadas().donacionesSegmentadas();
  }

  public List<DonacionSegmentadaDTO> donacionesPendientesAsignacion() {
    return donacionesEnDeposito().stream()
        .filter(d -> "PENDIENTE".equals(d.estado()))
        .toList();
  }

  public void generarAsignacion() {
    donacionesClient.generarPropuestasAsignacion();
  }

  // ---- Necesidades ----

  public List<NecesidadDTO> necesidades() {
    return donacionesClient.necesidades();
  }

  public void crearNecesidad(Object request) {
    donacionesClient.crearNecesidad(request);
  }

  // ---- Entidades ----

  public List<EntidadBeneficiariaDTO> entidades() {
    return donacionesClient.entidades();
  }

  public EntidadBeneficiariaDTO entidad(Long idEntidad) {
    return donacionesClient.entidad(idEntidad);
  }
}
