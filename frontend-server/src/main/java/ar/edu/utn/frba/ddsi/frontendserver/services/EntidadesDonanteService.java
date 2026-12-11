package ar.edu.utn.frba.ddsi.frontendserver.services;

import ar.edu.utn.frba.ddsi.frontendserver.clients.DonacionesClient;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.EntidadBeneficiariaDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.NecesidadDTO;
import ar.edu.utn.frba.ddsi.frontendserver.exceptions.ApiException;
import ar.edu.utn.frba.ddsi.frontendserver.exceptions.ServicioNoDisponibleException;
import org.springframework.stereotype.Service;

import java.text.Normalizer;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

// Entidades beneficiarias para el donante: búsqueda por nombre o dirección, filtro por la categoría
// que necesitan y por si tienen necesidades abiertas, con paginación
@Service
public class EntidadesDonanteService {
    private static final int POR_PAGINA = 9;
    private final DonacionesClient donacionesClient;

    public EntidadesDonanteService(DonacionesClient donacionesClient) {
        this.donacionesClient = donacionesClient;
    }

    public record EntidadVista(EntidadBeneficiariaDTO entidad, List<NecesidadDTO> necesidadesAbiertas, List<String> categorias) {
        public String resumenNecesidades() {
            return necesidadesAbiertas.stream()
                    .map(n -> n.subcategoriaResponse() != null ? n.subcategoriaResponse().nombre() : n.descripcion())
                    .filter(Objects::nonNull).distinct().collect(Collectors.joining(", "));
        }
    }

    public record Pagina(List<EntidadVista> entidades, int total, int totalSinFiltro, int pagina, int totalPaginas,
                         int desde, int hasta, List<String> categorias, boolean necesidadesDisponibles) {}

    public Pagina buscar(String texto, String categoria, boolean soloConNecesidades, int pagina) {
        List<EntidadBeneficiariaDTO> entidades = donacionesClient.entidades();

        // Si el listado de necesidades falla, las entidades se muestran igual (sin ese dato)
        List<NecesidadDTO> necesidades;
        boolean necesidadesDisponibles = true;
        try {
            necesidades = donacionesClient.necesidades();
        } catch (ApiException | ServicioNoDisponibleException e) {
            necesidades = List.of();
            necesidadesDisponibles = false;
        }
        Map<Long, List<NecesidadDTO>> abiertasPorEntidad = necesidades.stream()
                .filter(n -> !"CUBIERTA".equals(n.estado()))
                .filter(n -> n.solicitudResponse() != null && n.solicitudResponse().idEntidadBeneficiaria() != null)
                .collect(Collectors.groupingBy(n -> n.solicitudResponse().idEntidadBeneficiaria()));

        List<EntidadVista> todas = entidades.stream()
                .map(e -> {
                    List<NecesidadDTO> abiertas = abiertasPorEntidad.getOrDefault(e.idEntidadBeneficiaria(), List.of());
                    List<String> cats = abiertas.stream()
                            .map(n -> n.subcategoriaResponse() == null || n.subcategoriaResponse().categoriaResponse() == null
                                    ? null : n.subcategoriaResponse().categoriaResponse().nombre())
                            .filter(Objects::nonNull).distinct().sorted().toList();
                    return new EntidadVista(e, abiertas, cats);
                })
                .sorted(Comparator.comparing((EntidadVista v) -> v.necesidadesAbiertas().isEmpty())
                        .thenComparing(v -> v.entidad().razonSocial() == null ? "" : v.entidad().razonSocial()))
                .toList();

        String buscado = normalizar(texto);
        String cat = categoria == null || categoria.isBlank() ? null : categoria;
        List<EntidadVista> filtradas = todas.stream()
                .filter(v -> buscado.isEmpty()
                        || normalizar(v.entidad().razonSocial()).contains(buscado)
                        || normalizar(v.entidad().direccion()).contains(buscado))
                .filter(v -> cat == null || v.categorias().contains(cat))
                .filter(v -> !soloConNecesidades || !v.necesidadesAbiertas().isEmpty())
                .toList();

        int totalPaginas = Math.max(1, (int) Math.ceil(filtradas.size() / (double) POR_PAGINA));
        int pag = Math.min(Math.max(pagina, 1), totalPaginas);
        int inicio = (pag - 1) * POR_PAGINA;
        int fin = Math.min(inicio + POR_PAGINA, filtradas.size());
        List<String> categorias = todas.stream().flatMap(v -> v.categorias().stream()).distinct().sorted().toList();
        return new Pagina(filtradas.subList(inicio, fin), filtradas.size(), todas.size(), pag, totalPaginas,
                filtradas.isEmpty() ? 0 : inicio + 1, fin, categorias, necesidadesDisponibles);
    }

    // Sin tildes ni mayúsculas, para que "esperanza" encuentre "Esperanza" y "comunitario" a "Comunitário"
    private static String normalizar(String s) {
        if (s == null) return "";
        return Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase().trim();
    }
}
