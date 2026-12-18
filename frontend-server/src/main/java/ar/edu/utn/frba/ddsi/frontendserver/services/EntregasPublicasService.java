package ar.edu.utn.frba.ddsi.frontendserver.services;

import ar.edu.utn.frba.ddsi.frontendserver.clients.LogisticaClient;
import ar.edu.utn.frba.ddsi.frontendserver.dto.DonacionDestacadaDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.EntregaMapaDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.logistica.EntregaPublicaDTO;
import ar.edu.utn.frba.ddsi.frontendserver.services.interfaces.WebApiCallerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Arma lo que ve cualquier visitante sin iniciar sesión: las donaciones entregadas (de donaciones)
// con las fotos y la ubicación de la entrega (de logística)
@Service
public class EntregasPublicasService {
  private static final Logger log = LoggerFactory.getLogger(EntregasPublicasService.class);
  private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
  private static final int LIMITE_MAPA = 100;

  private final WebApiCallerService webApiCallerService;
  private final LogisticaClient logisticaClient;

  public EntregasPublicasService(WebApiCallerService webApiCallerService, LogisticaClient logisticaClient) {
    this.webApiCallerService = webApiCallerService;
    this.logisticaClient = logisticaClient;
  }

  // Carrusel de la landing: las destacadas de siempre, pero con la foto que subió la entidad al confirmar la entrega
  public List<DonacionDestacadaDTO> destacadasConFotoDeEntrega() {
    List<DonacionDestacadaDTO> destacadas = destacadas(10);
    if (destacadas.isEmpty()) {
      return destacadas;
    }
    Map<Long, EntregaPublicaDTO> entregas = entregasPorDonacion();
    List<DonacionDestacadaDTO> resultado = new ArrayList<>();
    for (DonacionDestacadaDTO d : destacadas) {
      EntregaPublicaDTO entrega = entregas.get(d.idDonacionSegmentada());
      if (entrega != null && entrega.fotos() != null && !entrega.fotos().isEmpty()) {
        resultado.add(new DonacionDestacadaDTO(d.idDonacionSegmentada(), d.categoria(), d.descripcionBien(),
            d.fechaDonacion(), d.cantidad(), d.unidad(), d.entidadBeneficiaria(), entrega.fotos().get(0)));
      } else {
        resultado.add(d);
      }
    }
    return resultado;
  }

  // Mapa público: una fila por cada entrega concretada en logística (siempre tiene marcador).
  // El detalle de la donación sale de donaciones cuando lo tiene; si no, se muestra un texto genérico.
  public List<EntregaMapaDTO> entregasParaMapa() {
    List<EntregaPublicaDTO> entregas = new ArrayList<>(entregasPorDonacion().values());
    entregas.sort(Comparator.comparing(EntregaPublicaDTO::fechaEntrega,
        Comparator.nullsLast(Comparator.reverseOrder())));

    Map<Long, DonacionDestacadaDTO> detalle = new HashMap<>();
    for (DonacionDestacadaDTO d : destacadas(LIMITE_MAPA)) {
      detalle.put(d.idDonacionSegmentada(), d);
    }

    List<EntregaMapaDTO> resultado = new ArrayList<>();
    for (EntregaPublicaDTO e : entregas) {
      DonacionDestacadaDTO d = detalle.get(e.idDonacion());
      List<String> fotos = e.fotos() != null ? e.fotos() : List.of();
      if (fotos.isEmpty() && d != null && d.pathFoto() != null && !d.pathFoto().isBlank()) {
        fotos = List.of(d.pathFoto());
      }
      String descripcion = d != null && d.descripcionBien() != null ? d.descripcionBien() : "Donación N° " + e.idDonacion();
      String entidad = d != null && d.entidadBeneficiaria() != null ? d.entidadBeneficiaria() : "Entidad beneficiaria";
      resultado.add(new EntregaMapaDTO(
          e.idDonacion(), descripcion,
          d != null ? d.categoria() : null,
          d != null ? d.cantidad() : null,
          d != null ? d.unidad() : null,
          entidad,
          e.fechaEntrega() != null ? e.fechaEntrega().format(FECHA) : "",
          e.direccion(), e.latitud(), e.longitud(), fotos));
    }
    return resultado;
  }

  private List<DonacionDestacadaDTO> destacadas(int limite) {
    try {
      List<DonacionDestacadaDTO> lista = webApiCallerService.getList(
          "/metricas/donaciones-destacadas?limite=" + limite, DonacionDestacadaDTO.class);
      return lista == null ? List.of() : lista;
    } catch (Exception e) {
      log.warn("No se pudieron cargar las donaciones entregadas: {}", e.getMessage());
      return List.of();
    }
  }

  private Map<Long, EntregaPublicaDTO> entregasPorDonacion() {
    Map<Long, EntregaPublicaDTO> mapa = new HashMap<>();
    try {
      List<EntregaPublicaDTO> entregas = logisticaClient.entregasPublicas();
      if (entregas != null) {
        for (EntregaPublicaDTO e : entregas) {
          if (e.idDonacion() == null) continue;
          EntregaPublicaDTO anterior = mapa.get(e.idDonacion());
          // Si hubiera dos para la misma donación, gana la más reciente
          if (anterior == null || (e.fechaEntrega() != null
              && (anterior.fechaEntrega() == null || e.fechaEntrega().isAfter(anterior.fechaEntrega())))) {
            mapa.put(e.idDonacion(), e);
          }
        }
      }
    } catch (Exception e) {
      log.warn("No se pudieron cargar las entregas públicas de logística: {}", e.getMessage());
    }
    return mapa;
  }
}
