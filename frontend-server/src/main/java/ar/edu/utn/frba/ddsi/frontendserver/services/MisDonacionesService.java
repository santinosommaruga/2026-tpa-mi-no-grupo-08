package ar.edu.utn.frba.ddsi.frontendserver.services;

import ar.edu.utn.frba.ddsi.frontendserver.clients.DonacionesClient;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.MiDonacionDTO;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

// Mis Donaciones del donante: filtros por estado, categoría, subcategoría y fechas, con paginación
@Service
public class MisDonacionesService {
    public static final Map<String, String> ESTADOS = new LinkedHashMap<>();
    public static final Map<String, String> BADGES = Map.of(
            "EN_DEPOSITO", "badge-deposito", "ASIGNADA", "badge-asignada", "LISTA", "badge-lista",
            "EN_CAMINO", "badge-traslado", "ENTREGADA", "badge-entregada", "ENTREGA_FALLIDA", "badge-fallida",
            "VENCIDA", "badge-vencida", "CANCELADA", "badge-vencida");

    static {
        ESTADOS.put("EN_DEPOSITO", "En depósito");
        ESTADOS.put("ASIGNADA", "Asignada");
        ESTADOS.put("LISTA", "Lista para entregar");
        ESTADOS.put("EN_CAMINO", "En traslado");
        ESTADOS.put("ENTREGADA", "Entregada");
        ESTADOS.put("ENTREGA_FALLIDA", "Entrega fallida");
        ESTADOS.put("VENCIDA", "Vencida");
        ESTADOS.put("CANCELADA", "Cancelada");
    }

    private final DonacionesClient donacionesClient;

    public MisDonacionesService(DonacionesClient donacionesClient) {
        this.donacionesClient = donacionesClient;
    }

    public record Filtro(String estado, String categoria, String subcategoria, LocalDate desde, LocalDate hasta,
                         int pagina, int porPagina) {
        public Filtro normalizado() {
            int tam = List.of(5, 10, 25).contains(porPagina) ? porPagina : 10;
            return new Filtro(vacio(estado), vacio(categoria), vacio(subcategoria), desde, hasta, Math.max(pagina, 1), tam);
        }

        public boolean activo() {
            return estado != null || categoria != null || subcategoria != null || desde != null || hasta != null;
        }

        private static String vacio(String s) {
            return s == null || s.isBlank() ? null : s;
        }
    }

    public record Pagina(List<MiDonacionDTO> donaciones, int total, int totalSinFiltro, int pagina, int totalPaginas,
                         int desde, int hasta, List<String> categorias, List<String> subcategorias) {}

    public Pagina buscar(Long idDonante, Filtro filtro) {
        Filtro f = filtro.normalizado();
        List<MiDonacionDTO> todas = donacionesClient.misDonaciones(idDonante).stream()
                .sorted(Comparator.comparing(MiDonacionDTO::fechaRegistro, Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(MiDonacionDTO::idDonacionSegmentada, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();

        List<MiDonacionDTO> filtradas = todas.stream()
                .filter(d -> f.estado() == null || f.estado().equals(d.estado()))
                .filter(d -> f.categoria() == null || f.categoria().equals(d.categoria()))
                .filter(d -> f.subcategoria() == null || f.subcategoria().equals(d.subcategoria()))
                .filter(d -> f.desde() == null || (d.fechaRegistro() != null && !d.fechaRegistro().isBefore(f.desde())))
                .filter(d -> f.hasta() == null || (d.fechaRegistro() != null && !d.fechaRegistro().isAfter(f.hasta())))
                .toList();

        int totalPaginas = Math.max(1, (int) Math.ceil(filtradas.size() / (double) f.porPagina()));
        int pagina = Math.min(f.pagina(), totalPaginas);
        int inicio = (pagina - 1) * f.porPagina();
        int fin = Math.min(inicio + f.porPagina(), filtradas.size());

        // Las opciones de los filtros salen de las propias donaciones del donante
        // (la subcategoría se acota a la categoría elegida)
        List<String> categorias = todas.stream().map(MiDonacionDTO::categoria).filter(Objects::nonNull).distinct().sorted().toList();
        List<String> subcategorias = todas.stream()
                .filter(d -> f.categoria() == null || f.categoria().equals(d.categoria()))
                .map(MiDonacionDTO::subcategoria).filter(Objects::nonNull).distinct().sorted().toList();

        return new Pagina(filtradas.subList(inicio, fin), filtradas.size(), todas.size(), pagina, totalPaginas,
                filtradas.isEmpty() ? 0 : inicio + 1, fin, categorias, subcategorias);
    }

    public static String etiqueta(String estado) {
        return ESTADOS.getOrDefault(estado, estado);
    }

    public static String badge(String estado) {
        return BADGES.getOrDefault(estado, "badge-info");
    }
}
