package ar.edu.utn.frba.ddsi.frontendserver.services;

import ar.edu.utn.frba.ddsi.frontendserver.clients.DonacionesClient;
import ar.edu.utn.frba.ddsi.frontendserver.dto.EstadoColaImportacionDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.ImportacionProgresoDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.BienDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.CategoriaDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.CambioEstadoDonacionSegmentadaRequestDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.DonacionDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.DonacionForm;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.DonacionSegmentadaDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.DonanteDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.DonanteForm;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.EntidadBeneficiariaDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.NecesidadDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.PropuestasDashboardResponseDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.SubcategoriaDTO;
import ar.edu.utn.frba.ddsi.frontendserver.exceptions.ValidationException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class DonacionesService {
  private final DonacionesClient donacionesClient;
  private final FotoStorageService fotoStorageService;

  public DonacionesService(DonacionesClient donacionesClient, FotoStorageService fotoStorageService) {
    this.donacionesClient = donacionesClient;
    this.fotoStorageService = fotoStorageService;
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
    validarBienesDonacion(form);
    List<MultipartFile> fotos = form.getBienes().stream()
        .map(DonacionForm.BienForm::getFoto)
        .filter(foto -> foto != null && !foto.isEmpty())
        .toList();
    Iterator<String> fotosGuardadas = fotoStorageService.guardar(fotos).iterator();

    List<Map<String, Object>> itemsRequest = new ArrayList<>();
    for (DonacionForm.BienForm bienForm : form.getBienes()) {
      Long idBien;
      if ("EXISTENTE".equals(bienForm.getModoBien())) {
        idBien = bienForm.getIdBien();
      } else {
        Map<String, Object> bienRequest = Map.of(
            "subcategoriaRequest", Map.of("idSubcategoria", bienForm.getIdSubcategoria()),
            "descripcion", bienForm.getDescripcionBien(),
            "tipoBien", bienForm.getTipoBien()
        );
        BienDTO bien = donacionesClient.crearBien(bienRequest);
        idBien = bien.idBien();
      }

      LocalDate fechaVto = null;
      if (bienForm.getFechaVencimiento() != null && !bienForm.getFechaVencimiento().isBlank()) {
        try { fechaVto = LocalDate.parse(bienForm.getFechaVencimiento()); } catch (Exception ignored) {}
      }

      String pathFoto = bienForm.getFoto() != null && !bienForm.getFoto().isEmpty()
          ? fotosGuardadas.next() : "";
      itemsRequest.add(Map.of(
          "idBien", idBien,
          "cantidad", bienForm.getCantidad() != null ? bienForm.getCantidad() : 1.0,
          "usado", Boolean.TRUE.equals(bienForm.getUsado()),
          "fechaVencimiento", fechaVto != null ? fechaVto.toString() : "",
          "path_foto", pathFoto
      ));
    }

    Map<String, Object> donacionRequest = Map.of(
        "idDonante", form.getIdDonante(),
        "descripcion", form.getDescripcion() != null ? form.getDescripcion() : "",
        "itemsADonar", itemsRequest
    );

    donacionesClient.crearDonacion(donacionRequest);
  }

  private void validarBienesDonacion(DonacionForm form) {
    if (form == null || form.getBienes() == null || form.getBienes().isEmpty()) {
      throw new ValidationException("La donación debe incluir al menos un bien.");
    }

    for (DonacionForm.BienForm bienForm : form.getBienes()) {
      if (bienForm == null) {
        throw new ValidationException("Revisá los bienes cargados en la donación.");
      }
      if ("EXISTENTE".equals(bienForm.getModoBien())) {
        if (bienForm.getIdBien() == null) {
          throw new ValidationException("Seleccioná un bien existente o elegí crear uno nuevo.");
        }
      } else if ("NUEVO".equals(bienForm.getModoBien())) {
        if (bienForm.getIdSubcategoria() == null
            || bienForm.getDescripcionBien() == null || bienForm.getDescripcionBien().isBlank()
            || bienForm.getTipoBien() == null || !Set.of("NORMAL", "PERECEDERO", "ESTADO_USO").contains(bienForm.getTipoBien())) {
          throw new ValidationException("Completá la descripción, subcategoría y tipo del bien nuevo.");
        }
        if ("PERECEDERO".equals(bienForm.getTipoBien())
            && (bienForm.getFechaVencimiento() == null || bienForm.getFechaVencimiento().isBlank())) {
          throw new ValidationException("La fecha de vencimiento es obligatoria para los bienes perecederos.");
        }
      } else {
        throw new ValidationException("Elegí si querés reutilizar un bien existente o crear uno nuevo.");
      }
    }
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

  public List<BienDTO> bienes() {
    return donacionesClient.bienes();
  }

  // ---- Depósito y asignación ----

  public List<DonacionSegmentadaDTO> donacionesEnDeposito() {
    return donacionesClient.donacionesSegmentadas().donacionesSegmentadas().stream()
        .filter(donacion -> "EN_DEPOSITO".equals(donacion.estado()))
        .toList();
  }

  public void marcarDonacionVencida(Long idDonacionSegmentada) {
    donacionesClient.cambiarEstadoDonacionSegmentada(idDonacionSegmentada,
        new CambioEstadoDonacionSegmentadaRequestDTO(
            idDonacionSegmentada,
            "VENCIDA",
            "Marcada como vencida desde el depósito."
        ));
  }

  public PropuestasDashboardResponseDTO donacionesPendientesAsignacion() {
    return donacionesClient.propuestasDeAsignacion();
  }

  public PropuestasDashboardResponseDTO generarAsignacion() {
    return donacionesClient.generarPropuestasAsignacion();
  }

  public void confirmarAsignacion(Long idPropuesta) {
    donacionesClient.confirmarAsignacion(idPropuesta);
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
