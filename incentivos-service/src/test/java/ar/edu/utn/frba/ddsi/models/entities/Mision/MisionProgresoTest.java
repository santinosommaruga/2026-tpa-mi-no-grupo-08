package ar.edu.utn.frba.ddsi.models.entities.Mision;

import ar.edu.utn.frba.ddsi.models.entities.Donacion.Bien.Bien;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.Categoria.CategoriaBien;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.Categoria.SubcategoriaBien;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.Donacion;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.EstadoDonacion;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.ItemDonacion.ItemDonacion;
import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
import ar.edu.utn.frba.ddsi.models.entities.Mision.TipoMision.Completitud;
import ar.edu.utn.frba.ddsi.models.entities.Mision.TipoMision.DonacionesExitosas;
import ar.edu.utn.frba.ddsi.models.entities.Mision.TipoMision.HabilDonador;
import ar.edu.utn.frba.ddsi.models.entities.Mision.TipoMision.Racha;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MisionProgresoTest {

    private static final CategoriaBien ROPA = categoria(1L, "Ropa");
    private static final CategoriaBien ALIMENTOS = categoria(2L, "Alimentos");
    private static final CategoriaBien HIGIENE = categoria(3L, "Higiene");

    private static CategoriaBien categoria(Long id, String nombre) {
        CategoriaBien categoria = new CategoriaBien();
        categoria.setId(id);
        categoria.setNombre(nombre);
        return categoria;
    }

    private static Donacion donacion(EstadoDonacion estado, LocalDate fecha, long cantidad, CategoriaBien categoria) {
        CategoriaBien copia = categoria(categoria.getId(), categoria.getNombre());
        SubcategoriaBien subcategoria = new SubcategoriaBien();
        subcategoria.setCategoria(copia);
        Bien bien = new Bien();
        bien.setSubcategoria(subcategoria);
        ItemDonacion item = new ItemDonacion();
        item.setBien(bien);
        item.setCantidad(cantidad);
        Donacion donacion = new Donacion();
        donacion.setEstado(estado);
        donacion.setFecha(fecha);
        donacion.setItemsDonacion(new ArrayList<>(List.of(item)));
        return donacion;
    }

    private static Donacion donacion(long cantidad, CategoriaBien categoria) {
        return donacion(EstadoDonacion.EN_DEPOSITO, LocalDate.now(), cantidad, categoria);
    }

    private static Donante donanteCon(Donacion... donaciones) {
        Donante donante = new Donante();
        donante.setDonaciones(new ArrayList<>(Arrays.asList(donaciones)));
        return donante;
    }

    private static LocalDate haceMeses(int meses) {
        return YearMonth.now().minusMonths(meses).atDay(10);
    }

    @Test
    void habilDonadorMideLaDonacionMasGrandeYNoSumaDistintasDonaciones() {
        HabilDonador mision = new HabilDonador();
        mision.setCantidadBienesNecesaria(10);

        assertEquals(40, mision.progreso(donanteCon(donacion(4, ROPA), donacion(3, ROPA))));
        assertEquals(100, mision.progreso(donanteCon(donacion(25, ROPA))));
        assertEquals(0, mision.progreso(donanteCon()));
    }

    @Test
    void completitudCuentaCategoriasDistintasAunqueVenganDeOtrasDonaciones() {
        Completitud mision = new Completitud();
        mision.setCantidadCategoriasNecesarias(2);

        assertEquals(50, mision.progreso(donanteCon(donacion(1, ROPA), donacion(5, ROPA))));
        assertEquals(100, mision.progreso(donanteCon(donacion(1, ROPA), donacion(1, ALIMENTOS), donacion(1, HIGIENE))));
        assertEquals(0, mision.progreso(donanteCon()));
    }

    @Test
    void donacionesExitosasSoloCuentaLasEntregadas() {
        DonacionesExitosas mision = new DonacionesExitosas();
        mision.setCantidadDonacionesExitosasNecesarias(4);
        Donante donante = donanteCon(
                donacion(EstadoDonacion.ENTREGADA, LocalDate.now(), 1, ROPA),
                donacion(EstadoDonacion.EN_CAMINO, LocalDate.now(), 1, ROPA),
                donacion(EstadoDonacion.ENTREGA_FALLIDA, LocalDate.now(), 1, ROPA),
                donacion(EstadoDonacion.ENTREGADA, LocalDate.now(), 1, ROPA));

        assertEquals(50, mision.progreso(donante));
    }

    @Test
    void rachaCuentaMesesConsecutivosHastaElUltimoConDonacion() {
        Racha mision = new Racha();
        mision.setCantidadMesesParaRacha(4);
        Donante donante = donanteCon(
                donacion(EstadoDonacion.ENTREGADA, haceMeses(0), 1, ROPA),
                donacion(EstadoDonacion.ENTREGADA, haceMeses(1), 1, ROPA),
                donacion(EstadoDonacion.ENTREGADA, haceMeses(1), 1, ROPA),
                donacion(EstadoDonacion.ENTREGADA, haceMeses(2), 1, ROPA),
                donacion(EstadoDonacion.ENTREGADA, haceMeses(5), 1, ROPA));

        assertEquals(75, mision.progreso(donante));
    }

    @Test
    void rachaSigueVigenteSiElUltimoMesConDonacionFueElAnterior() {
        Racha mision = new Racha();
        mision.setCantidadMesesParaRacha(2);
        Donante donante = donanteCon(
                donacion(EstadoDonacion.ENTREGADA, haceMeses(1), 1, ROPA),
                donacion(EstadoDonacion.ENTREGADA, haceMeses(2), 1, ROPA));

        assertEquals(100, mision.progreso(donante));
    }

    @Test
    void rachaSePierdeSiPasaUnMesCompletoSinDonar() {
        Racha mision = new Racha();
        mision.setCantidadMesesParaRacha(3);
        Donante donante = donanteCon(
                donacion(EstadoDonacion.ENTREGADA, haceMeses(2), 1, ROPA),
                donacion(EstadoDonacion.ENTREGADA, haceMeses(3), 1, ROPA),
                donacion(EstadoDonacion.ENTREGADA, haceMeses(4), 1, ROPA));

        assertEquals(0, mision.progreso(donante));
    }

    @Test
    void laDistanciaAlObjetivoEsLoQueFaltaParaElCien() {
        HabilDonador mision = new HabilDonador();
        mision.setCantidadBienesNecesaria(10);

        assertEquals(70, mision.distanciaAObjetivo(donanteCon(donacion(3, ROPA))));
        assertEquals(0, mision.distanciaAObjetivo(donanteCon(donacion(30, ROPA))));
    }

    @Test
    void losObjetivosTienenQueSerMayoresACero() {
        assertThrows(IllegalArgumentException.class, () -> new HabilDonador().setCantidadBienesNecesaria(0));
        assertThrows(IllegalArgumentException.class, () -> new Completitud().setCantidadCategoriasNecesarias(0));
        assertThrows(IllegalArgumentException.class, () -> new DonacionesExitosas().setCantidadDonacionesExitosasNecesarias(-1));
        assertThrows(IllegalArgumentException.class, () -> new Racha().setCantidadMesesParaRacha(0));
    }
}
