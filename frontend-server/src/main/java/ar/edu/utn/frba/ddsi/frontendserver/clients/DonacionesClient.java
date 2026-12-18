package ar.edu.utn.frba.ddsi.frontendserver.clients;

import ar.edu.utn.frba.ddsi.frontendserver.dto.EstadoColaImportacionDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.ImportacionProgresoDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.BienDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.CategoriaDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.CambioEstadoDonacionSegmentadaRequestDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.ColeccionBienesDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.ColeccionCategoriasDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.ColeccionDonacionesSegmentadasDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.ColeccionDonantesListDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.ColeccionEntidadesDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.ColeccionNecesidadesDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.ColeccionSubcategoriasDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.DonacionesDelDonanteDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.DonacionesSegmentadasPorEstadoDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.DonanteDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.EntidadBeneficiariaDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.NecesidadDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.PropuestasDashboardResponseDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.RepresentanteDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.SubcategoriaDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DonacionesClient extends ApiClient {

  public DonacionesClient(@Value("${donaciones.service.url:http://localhost:8080}") String baseUrl) {
    super(baseUrl, "Donaciones");
  }

  private void auth(org.springframework.http.HttpHeaders h) {
    String token = tokenDeSesion();
    if (token != null) h.set("Authorization", "Bearer " + token);
  }

  // ---- Donantes ----

  public DonanteDTO donante(Long idDonante) {
    return llamar(() -> http.get().uri("/donantes/{id}", idDonante)
        .headers(this::auth).retrieve().body(DonanteDTO.class));
  }

  public List<DonanteDTO> listarDonantes() {
    return llamar(() -> http.get().uri("/donantes")
        .headers(this::auth).retrieve()
        .body(ColeccionDonantesListDTO.class)).donantes();
  }

  // Búsqueda por nombre o documento (donaciones devuelve como máximo 10)
  public List<DonanteDTO> buscarDonantes(String texto) {
    return llamar(() -> http.get().uri("/donantes/buscar?texto={texto}", texto)
            .headers(this::auth).retrieve()
            .body(new ParameterizedTypeReference<List<DonanteDTO>>() {}));
  }

  // Varios donantes por id en un solo pedido (los del depósito), en vez de traerlos a todos
  public List<DonanteDTO> donantesPorIds(List<Long> ids) {
    if (ids == null || ids.isEmpty()) return List.of();
    String idsSeparadosPorComa = ids.stream().map(String::valueOf).collect(java.util.stream.Collectors.joining(","));
    return llamar(() -> http.get().uri("/donantes/por-ids?ids={ids}", idsSeparadosPorComa)
        .headers(this::auth).retrieve()
        .body(new ParameterizedTypeReference<List<DonanteDTO>>() {}));
  }

  public DonanteDTO crearDonante(Object request) {
    return llamar(() -> http.post().uri("/donantes")
        .headers(this::auth).contentType(MediaType.APPLICATION_JSON)
        .body(request).retrieve().body(DonanteDTO.class));
  }

  public DonanteDTO crearDonanteDesdeAdministracion(Object request) {
    return llamar(() -> http.post().uri("/donantes/administracion")
        .headers(this::auth).contentType(MediaType.APPLICATION_JSON)
        .body(request).retrieve().body(DonanteDTO.class));
  }

  public DonacionesDelDonanteDTO donacionesDelDonante(Long idDonante) {
    return llamar(() -> http.get().uri("/donantes/{id}/donaciones", idDonante)
        .headers(this::auth).retrieve().body(DonacionesDelDonanteDTO.class));
  }

  // Donaciones segmentadas del donante, con estado, categoría y entidad asignada
  public java.util.List<ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.MiDonacionDTO> misDonaciones(Long idDonante) {
    var r = llamar(() -> http.get().uri("/donantes/{id}/donaciones/segmentadas", idDonante)
        .headers(this::auth).retrieve().body(ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.MisDonacionesDTO.class));
    return r == null || r.donacionesSegmentadas() == null ? java.util.List.of() : r.donacionesSegmentadas();
  }

  // PUT /donantes/{id}: el donante actualiza sus datos de contacto
  public DonanteDTO actualizarDonante(Long idDonante, Object request) {
    return llamar(() -> http.put().uri("/donantes/{id}", idDonante)
        .headers(this::auth).contentType(org.springframework.http.MediaType.APPLICATION_JSON)
        .body(request).retrieve().body(DonanteDTO.class));
  }

  // ---- Categorías y Subcategorías ----

  public List<CategoriaDTO> categorias() {
    return llamar(() -> http.get().uri("/categorias")
        .headers(this::auth).retrieve()
        .body(ColeccionCategoriasDTO.class)).categorias();
  }

  public List<SubcategoriaDTO> subcategoriasPorCategoria(Long idCategoria) {
    return llamar(() -> http.get().uri("/categorias/{id}/subcategorias", idCategoria)
        .headers(this::auth).retrieve()
        .body(ColeccionSubcategoriasDTO.class)).subcategorias();
  }

  public List<SubcategoriaDTO> todasLasSubcategorias() {
    return llamar(() -> http.get().uri("/subcategorias")
        .headers(this::auth).retrieve()
        .body(new ParameterizedTypeReference<ColeccionSubcategoriasDTO>() {})).subcategorias();
  }

  // ---- Bienes ----

  public List<BienDTO> bienes() {
    return llamar(() -> http.get().uri("/bienes")
        .headers(this::auth).retrieve()
        .body(ColeccionBienesDTO.class)).bienes();
  }

  public BienDTO crearBien(Object request) {
    return llamar(() -> http.post().uri("/bienes")
        .headers(this::auth).contentType(MediaType.APPLICATION_JSON)
        .body(request).retrieve().body(BienDTO.class));
  }

  // ---- Entidades beneficiarias ----

  public List<EntidadBeneficiariaDTO> entidades() {
    return llamar(() -> http.get().uri("/entidades-beneficiarias")
        .headers(this::auth).retrieve()
        .body(ColeccionEntidadesDTO.class)).entidadesBeneficiarias();
  }

  public EntidadBeneficiariaDTO entidad(Long idEntidad) {
    return llamar(() -> http.get().uri("/entidades-beneficiarias/{id}", idEntidad)
        .headers(this::auth).retrieve().body(EntidadBeneficiariaDTO.class));
  }

  public EntidadBeneficiariaDTO crearEntidadBeneficiaria(Object request) {
    return llamar(() -> http.post().uri("/entidades-beneficiarias")
            .headers(this::auth).contentType(MediaType.APPLICATION_JSON)
            .body(request).retrieve().body(EntidadBeneficiariaDTO.class));
  }

  // ---- Representantes ----

  public List<RepresentanteDTO> obtenerRepresentantesDeEntidad(Long idEntidad) {
    record RepresentantesResponse(Long idEntidadBeneficiaria, List<RepresentanteDTO> representantes) {}
    RepresentantesResponse response = llamar(() -> http.get().uri("/entidades-beneficiarias/{id}/representantes", idEntidad)
            .headers(this::auth).retrieve().body(RepresentantesResponse.class));
    return response != null && response.representantes() != null ? response.representantes() : List.of();
  }

  public RepresentanteDTO crearRepresentante(Object request) {
    return llamar(() -> http.post().uri("/representantes")
            .headers(this::auth).contentType(MediaType.APPLICATION_JSON)
            .body(request).retrieve().body(RepresentanteDTO.class));
  }

  public RepresentanteDTO actualizarRepresentante(Long idRepresentante, Object request) {
    return llamar(() -> http.put().uri("/representantes/{id}", idRepresentante)
            .headers(this::auth).contentType(MediaType.APPLICATION_JSON)
            .body(request).retrieve().body(RepresentanteDTO.class));
  }

  public void eliminarRepresentante(Long idRepresentante) {
    ejecutar(() -> http.delete().uri("/representantes/{id}", idRepresentante)
            .headers(this::auth).retrieve().toBodilessEntity());
  }

  // ---- Donaciones ----

  public Object crearDonacion(Object request) {
    return llamar(() -> http.post().uri("/donaciones")
        .headers(this::auth).contentType(MediaType.APPLICATION_JSON)
        .body(request).retrieve().body(Object.class));
  }

  public ColeccionDonacionesSegmentadasDTO donacionesSegmentadas() {
    return llamar(() -> http.get().uri("/donaciones/segmentadas")
        .headers(this::auth).retrieve()
        .body(ColeccionDonacionesSegmentadasDTO.class));
  }

  public DonacionesSegmentadasPorEstadoDTO donacionesSegmentadasPorEstado(String estado) {
    return llamar(() -> http.get().uri("/donaciones/segmentadas/estados?estado={estado}", estado)
        .headers(this::auth).retrieve()
        .body(DonacionesSegmentadasPorEstadoDTO.class));
  }

  // ---- Solicitudes ----

  public record SolicitudClientResponse(
          Long idSolicitud,
          String fechaRegistro,
          String tipoSolicitud,
          Long idEntidadBeneficiaria,
          String estado,
          String plazo
  ) {}

  public SolicitudClientResponse crearSolicitud(Object request) {
    return llamar(() -> http.post().uri("/solicitudes")
            .headers(this::auth).contentType(MediaType.APPLICATION_JSON)
            .body(request).retrieve().body(SolicitudClientResponse.class));
  }

  public void cambiarEstadoDonacionSegmentada(Long id, CambioEstadoDonacionSegmentadaRequestDTO request) {
    ejecutar(() -> http.post().uri("/donaciones/segmentadas/{id}/estado", id)
        .headers(this::auth).contentType(MediaType.APPLICATION_JSON)
        .body(request).retrieve().toBodilessEntity());
  }

  public PropuestasDashboardResponseDTO propuestasDeAsignacion() {
    return llamar(() -> http.get().uri("/donaciones/segmentadas/propuestas-asignacion")
        .headers(this::auth).retrieve()
        .body(PropuestasDashboardResponseDTO.class));
  }

  // Una página de donaciones pendientes de asignación (pagina base 0), sin traer todas
  public PropuestasDashboardResponseDTO propuestasDeAsignacion(int pagina, int tamanio) {
    return llamar(() -> http.get().uri("/donaciones/segmentadas/propuestas-asignacion?pagina={p}&tamanio={t}", pagina, tamanio)
        .headers(this::auth).retrieve()
        .body(PropuestasDashboardResponseDTO.class));
  }

  // ---- Necesidades ----

  public List<NecesidadDTO> necesidades() {
    return llamar(() -> http.get().uri("/necesidades")
        .headers(this::auth).retrieve()
        .body(ColeccionNecesidadesDTO.class)).necesidades();
  }

  public Object crearNecesidad(Object request) {
    return llamar(() -> http.post().uri("/necesidades")
            .headers(this::auth).contentType(MediaType.APPLICATION_JSON)
            .body(request).retrieve().body(Object.class));
  }

  // ---- Matchmaking ----

  public PropuestasDashboardResponseDTO generarPropuestasAsignacion() {
    return llamar(() -> http.post().uri("/donaciones/segmentadas/propuestas-asignacion")
        .headers(this::auth).retrieve().body(PropuestasDashboardResponseDTO.class));
  }

  public void confirmarAsignacion(Long idPropuesta) {
    ejecutar(() -> http.patch().uri("/donaciones/segmentadas/propuestas-asignacion/{id}", idPropuesta)
        .headers(this::auth).retrieve().toBodilessEntity());
  }

  // ---- Importación Masiva de Donantes ----

  public Object importarDonantes(Object request) {
    return llamar(() -> http.post().uri("/donantes/importacion")
            .headers(this::auth).contentType(MediaType.APPLICATION_JSON)
            .body(request).retrieve().body(Object.class));
  }

  public EstadoColaImportacionDTO obtenerEstadoColaImportacion() {
    return llamar(() -> http.get().uri("/donantes/importacion/cola")
            .headers(this::auth).retrieve().body(EstadoColaImportacionDTO.class));
  }

  public ImportacionProgresoDTO obtenerProgresoImportacion(String path) {
    return llamar(() -> http.get().uri("/donantes/importacion/progreso?path={path}", path != null ? path : "")
            .headers(this::auth).retrieve().body(ImportacionProgresoDTO.class));
  }
}
