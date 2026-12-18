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
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.MiDonacionDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.DonanteDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.DonanteForm;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.EntidadBeneficiariaDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.NecesidadDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.PropuestasDashboardResponseDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.RepresentanteDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.SubcategoriaDTO;
import ar.edu.utn.frba.ddsi.frontendserver.exceptions.ValidationException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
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

  public List<DonanteDTO> buscarDonantes(String texto) {
    return donacionesClient.buscarDonantes(texto);
  }

  public List<DonanteDTO> donantesPorIds(List<Long> ids) {
    return donacionesClient.donantesPorIds(ids);
  }

  public DonanteDTO registrarDonante(DonanteForm form) {
    return registrarDonante(form, false);
  }

  public DonanteDTO registrarDonanteDesdeAdministracion(DonanteForm form) {
    return registrarDonante(form, true);
  }

  private DonanteDTO registrarDonante(DonanteForm form, boolean desdeAdministracion) {
    boolean esHumano = "HUMANO".equalsIgnoreCase(form.getTipoDonante());

    String nombreORazonSocial = esHumano
            ? ((form.getNombre() != null ? form.getNombre() : "") + " " + (form.getApellido() != null ? form.getApellido() : "")).trim()
            : form.getRazonSocial();

    if (nombreORazonSocial == null || nombreORazonSocial.isBlank()) {
      nombreORazonSocial = "Donante Anonimo";
    }

    Long numeroDoc = null;
    if (form.getDocumento() != null && !form.getDocumento().isBlank()) {
      try {
        numeroDoc = Long.parseLong(form.getDocumento().replaceAll("[^0-9]", ""));
      } catch (NumberFormatException ignored) {}
    }

    String tipoContacto = form.getTipoContactoPreferido();
    if (tipoContacto == null || tipoContacto.isBlank() || "EMAIL".equalsIgnoreCase(tipoContacto)) {
      tipoContacto = "MAIL";
    }

    Map<String, Object> request = new HashMap<>();
    request.put("tipoDonante", esHumano ? "HUMANO" : "JURIDICO");
    request.put("nombreORazonSocial", nombreORazonSocial);
    request.put("numeroDocumentoOCuil", numeroDoc != null ? numeroDoc : 0L);
    request.put("tipoJuridico", !esHumano && form.getTipoJuridico() != null ? form.getTipoJuridico().trim() : "");
    request.put("rubro", !esHumano && form.getRubro() != null ? form.getRubro().trim() : "");
    request.put("genero", esHumano && form.getGenero() != null && !form.getGenero().isBlank()
        ? form.getGenero().charAt(0) : "X");
    request.put("direccion", form.getDireccion() != null && !form.getDireccion().isBlank() ? form.getDireccion() : "Sin direccion especificada");
    request.put("tipoContactoPreferido", tipoContacto);
    request.put("mail", form.getMail() != null ? form.getMail().trim() : "");
    request.put("telefono", form.getTelefono() != null ? form.getTelefono().trim() : "");

    return desdeAdministracion
        ? donacionesClient.crearDonanteDesdeAdministracion(request)
        : donacionesClient.crearDonante(request);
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
          "path_foto", pathFoto,
          "peso", bienForm.getPeso(),
          "alto", bienForm.getAlto(),
          "ancho", bienForm.getAncho(),
          "profundidad", bienForm.getProfundidad()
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
      if (!positivo(bienForm.getPeso()) || !positivo(bienForm.getAlto())
          || !positivo(bienForm.getAncho()) || !positivo(bienForm.getProfundidad())) {
        throw new ValidationException("Completá el peso y las medidas del bulto de cada bien.");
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

  private static boolean positivo(Double valor) {
    return valor != null && valor > 0;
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

  public List<MiDonacionDTO> donacionesAsignadasAEntidad(Long idEntidad) {
    var respuesta = donacionesClient.donacionesSegmentadasPorEstado("ASIGNADA");
    if (respuesta == null || respuesta.donacionesSegmentadas() == null) {
      return List.of();
    }
    return respuesta.donacionesSegmentadas().stream()
        .filter(donacion -> Objects.equals(donacion.idEntidadBeneficiaria(), idEntidad))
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

  public PropuestasDashboardResponseDTO donacionesPendientesAsignacion(int pagina, int tamanio) {
    return donacionesClient.propuestasDeAsignacion(pagina, tamanio);
  }

  public PropuestasDashboardResponseDTO generarAsignacion() {
    return donacionesClient.generarPropuestasAsignacion();
  }

  public void confirmarAsignacion(Long idPropuesta) {
    donacionesClient.confirmarAsignacion(idPropuesta);
  }

  // ---- Solicitudes y Necesidades ----

  public List<NecesidadDTO> necesidades() {
    return donacionesClient.necesidades();
  }

  public void crearNecesidad(Object request) {
    donacionesClient.crearNecesidad(request);
  }

  @SuppressWarnings("unchecked")
  public void registrarSolicitudYNecesidades(Long idEntidad, Map<String, Object> body) {
    if (body == null) body = new HashMap<>();

    String tipoSolicitud = (String) body.get("tipoSolicitud");
    if (tipoSolicitud == null || tipoSolicitud.isBlank()) {
      tipoSolicitud = "RECURRENTE";
    } else {
      tipoSolicitud = tipoSolicitud.trim().toUpperCase();
    }

    String plazo = (String) body.get("plazo");
    if ("RECURRENTE".equalsIgnoreCase(tipoSolicitud) && (plazo == null || plazo.isBlank())) {
      plazo = "MENSUAL";
    }

    // 1. Registrar la Solicitud en el microservicio de donaciones
    Map<String, Object> solicitudReq = new HashMap<>();
    solicitudReq.put("tipoSolicitud", tipoSolicitud);
    solicitudReq.put("idEntidadBeneficiaria", idEntidad);
    if (plazo != null && !plazo.isBlank()) {
      solicitudReq.put("plazo", plazo.trim().toUpperCase());
    }

    var solicitudResp = donacionesClient.crearSolicitud(solicitudReq);
    Long idSolicitud = solicitudResp != null ? solicitudResp.idSolicitud() : null;

    // 2. Registrar cada Necesidad (bien) en el microservicio de donaciones
    List<Map<String, Object>> bienes = (List<Map<String, Object>>) body.get("bienes");
    if (bienes != null && !bienes.isEmpty()) {
      for (Map<String, Object> bien : bienes) {
        if (bien == null) continue;
        Object idSubObj = bien.get("idSubcategoria");
        Long idSubcategoria = null;
        if (idSubObj instanceof Number) {
          idSubcategoria = ((Number) idSubObj).longValue();
        } else if (idSubObj != null) {
          try { idSubcategoria = Long.parseLong(idSubObj.toString()); } catch (Exception ignored) {}
        }

        String descripcion = (String) bien.get("descripcion");
        Object cantObj = bien.get("cantidad");
        int cantidad = 1;
        if (cantObj instanceof Number) {
          cantidad = ((Number) cantObj).intValue();
        } else if (cantObj != null) {
          try { cantidad = Integer.parseInt(cantObj.toString()); } catch (Exception ignored) {}
        }

        String unidad = (String) bien.get("unidad");
        if (unidad == null || unidad.isBlank() || "---".equals(unidad)) {
          unidad = "UNIDADES";
        }

        Map<String, Object> solMap = new HashMap<>();
        solMap.put("idSolicitud", idSolicitud);

        Map<String, Object> subMap = new HashMap<>();
        subMap.put("idSubcategoria", idSubcategoria);

        Map<String, Object> necesidadReq = new HashMap<>();
        necesidadReq.put("solicitudRequest", solMap);
        necesidadReq.put("subcategoriaRequest", subMap);
        necesidadReq.put("descripcion", descripcion != null ? descripcion : "");
        necesidadReq.put("cantidad", cantidad);
        necesidadReq.put("unidad", unidad.trim().toUpperCase());

        donacionesClient.crearNecesidad(necesidadReq);
      }
    }
  }

  // ---- Entidades ----

  public List<EntidadBeneficiariaDTO> entidades() {
    return donacionesClient.entidades();
  }

  public EntidadBeneficiariaDTO entidad(Long idEntidad) {
    return donacionesClient.entidad(idEntidad);
  }

  public EntidadBeneficiariaDTO registrarEntidad(String razonSocial, String direccion, String telefono, String mail) {
    return registrarEntidad(razonSocial, direccion, telefono, mail, null, null);
  }

  public EntidadBeneficiariaDTO registrarEntidad(String razonSocial, String direccion, String telefono, String mail, Double latitud, Double longitud) {
    String cleanName = (razonSocial != null && !razonSocial.isBlank()) ? razonSocial.trim() : "Entidad Beneficiaria";
    String cleanDir = (direccion != null && !direccion.isBlank()) ? direccion.trim() : "Sin direccion especificada";
    String cleanTel = (telefono != null && !telefono.isBlank()) ? telefono.trim() : "011 0000-0000";

    if (latitud == null || longitud == null) {
      Double[] coords = geocodificarDireccion(cleanDir);
      if (coords != null) {
        latitud = coords[0];
        longitud = coords[1];
      }
    }

    Map<String, Object> request = new HashMap<>();
    request.put("razonSocial", cleanName);
    request.put("direccion", cleanDir);
    request.put("telefono", cleanTel);
    if (latitud != null) request.put("latitud", latitud);
    if (longitud != null) request.put("longitud", longitud);

    return donacionesClient.crearEntidadBeneficiaria(request);
  }

  // ---- Representantes ----

  public List<RepresentanteDTO> listarRepresentantesDeEntidad(Long idEntidad) {
    return donacionesClient.obtenerRepresentantesDeEntidad(idEntidad);
  }

  public RepresentanteDTO crearRepresentante(Long idEntidad, String nombre, String telefono, String mail, String whatsapp, String tipoContactoPreferido) {
    String cleanName = (nombre != null && !nombre.isBlank()) ? nombre.trim() : "Representante";
    String cleanTel = (telefono != null && !telefono.isBlank()) ? telefono.trim() : "";
    String cleanMail = (mail != null && !mail.isBlank()) ? mail.trim() : "";
    String cleanWsp = (whatsapp != null && !whatsapp.isBlank()) ? whatsapp.trim() : cleanTel;

    String tipoContacto = (tipoContactoPreferido != null && !tipoContactoPreferido.isBlank())
            ? tipoContactoPreferido.trim().toUpperCase()
            : (!cleanMail.isEmpty() ? "MAIL" : (!cleanTel.isEmpty() ? "TELEFONO" : "MAIL"));

    Map<String, Object> request = new HashMap<>();
    request.put("idRepresentado", idEntidad);
    request.put("tipoRepresentado", "ENTIDAD_BENEFICIARIA");
    request.put("nombre", cleanName);
    request.put("telefono", cleanTel);
    request.put("mail", cleanMail);
    request.put("whatsapp", cleanWsp);
    request.put("tipoContactoPreferido", tipoContacto);

    return donacionesClient.crearRepresentante(request);
  }

  public RepresentanteDTO actualizarRepresentante(Long idRepresentante, Long idEntidad, String nombre, String telefono, String mail, String whatsapp, String tipoContactoPreferido) {
    String cleanName = (nombre != null && !nombre.isBlank()) ? nombre.trim() : "Representante";
    String cleanTel = (telefono != null && !telefono.isBlank()) ? telefono.trim() : "";
    String cleanMail = (mail != null && !mail.isBlank()) ? mail.trim() : "";
    String cleanWsp = (whatsapp != null && !whatsapp.isBlank()) ? whatsapp.trim() : cleanTel;

    String tipoContacto = (tipoContactoPreferido != null && !tipoContactoPreferido.isBlank())
            ? tipoContactoPreferido.trim().toUpperCase()
            : (!cleanMail.isEmpty() ? "MAIL" : (!cleanTel.isEmpty() ? "TELEFONO" : "MAIL"));

    Map<String, Object> request = new HashMap<>();
    request.put("idRepresentante", idRepresentante);
    request.put("idRepresentado", idEntidad);
    request.put("tipoRepresentado", "ENTIDAD_BENEFICIARIA");
    request.put("nombre", cleanName);
    request.put("telefono", cleanTel);
    request.put("mail", cleanMail);
    request.put("whatsapp", cleanWsp);
    request.put("tipoContactoPreferido", tipoContacto);

    return donacionesClient.actualizarRepresentante(idRepresentante, request);
  }

  public void eliminarRepresentante(Long idRepresentante) {
    donacionesClient.eliminarRepresentante(idRepresentante);
  }

  private Double[] geocodificarDireccion(String direccion) {
    try {
      String query = direccion.trim();
      if (!query.toLowerCase().contains("argentina")) {
        query += ", Buenos Aires, Argentina";
      }
      String urlStr = "https://nominatim.openstreetmap.org/search?format=json&limit=1&q=" +
              java.net.URLEncoder.encode(query, java.nio.charset.StandardCharsets.UTF_8);
      java.net.URL url = new java.net.URI(urlStr).toURL();
      java.net.HttpURLConnection conn = (java.net.HttpURLConnection) url.openConnection();
      conn.setRequestMethod("GET");
      conn.setRequestProperty("User-Agent", "DonaTrack-FrontendServer/1.0");
      conn.setConnectTimeout(3000);
      conn.setReadTimeout(3000);

      if (conn.getResponseCode() == 200) {
        try (java.io.InputStream is = conn.getInputStream()) {
          String json = new String(is.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
          int latIdx = json.indexOf("\"lat\":\"");
          int lonIdx = json.indexOf("\"lon\":\"");
          if (latIdx != -1 && lonIdx != -1) {
            latIdx += 7;
            int latEnd = json.indexOf("\"", latIdx);
            lonIdx += 7;
            int lonEnd = json.indexOf("\"", lonIdx);
            if (latEnd > latIdx && lonEnd > lonIdx) {
              double lat = Double.parseDouble(json.substring(latIdx, latEnd));
              double lon = Double.parseDouble(json.substring(lonIdx, lonEnd));
              return new Double[]{lat, lon};
            }
          }
        }
      }
    } catch (Exception ignored) {}
    return null;
  }
}
