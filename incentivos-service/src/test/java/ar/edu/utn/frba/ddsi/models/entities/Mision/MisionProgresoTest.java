package ar.edu.utn.frba.ddsi.models.entities.Mision;

import ar.edu.utn.frba.ddsi.models.entities.Categoria.Categoria;
import ar.edu.utn.frba.ddsi.models.entities.Categoria.Colaborador;
import ar.edu.utn.frba.ddsi.models.entities.Categoria.EstadoCategoria;
import ar.edu.utn.frba.ddsi.models.entities.Categoria.Sostenedor;
import ar.edu.utn.frba.ddsi.models.entities.Categoria.Transformador;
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
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class MisionProgresoTest {

    private Donante donanteCon(Donacion... donaciones) {
        Donante donante = new Donante();
        donante.setDonaciones(new ArrayList<>(Arrays.asList(donaciones)));
        return donante;
    }

    private Donante donanteSinDonaciones() {
        return new Donante();
    }

    private CategoriaBien categoria(String nombre) {
        CategoriaBien c = new CategoriaBien();
        c.setNombre(nombre);
        return c;
    }

    private ItemDonacion item(long cantidad, CategoriaBien categoria) {
        SubcategoriaBien sub = new SubcategoriaBien();
        sub.setCategoria(categoria);
        Bien bien = new Bien();
        bien.setSubcategoria(sub);
        ItemDonacion item = new ItemDonacion();
        item.setBien(bien);
        item.setCantidad(cantidad);
        return item;
    }

    private Donacion donacion(LocalDate fecha, EstadoDonacion estado, ItemDonacion... items) {
        Donacion d = new Donacion();
        d.setFecha(fecha);
        d.setEstado(estado);
        d.setItemsDonacion(new ArrayList<>(Arrays.asList(items)));
        return d;
    }

    private Mision misionEnEstado(EstadoMision estado) {
        HabilDonador mision = new HabilDonador();
        mision.setEstado(estado);
        return mision;
    }

    @Nested
    @DisplayName("HabilDonador: donacion que supere X cantidad de bienes")
    class HabilDonadorTest {

        private HabilDonador misionNecesita(int cantidad) {
            HabilDonador m = new HabilDonador();
            m.setCantidadBienesNecesaria(cantidad);
            m.setEstado(EstadoMision.EN_CURSO);
            return m;
        }

        @Test
        @DisplayName("sin donaciones el progreso es 0 y la distancia 100")
        void sinDonaciones() {
            HabilDonador mision = misionNecesita(10);
            Donante donante = donanteSinDonaciones();

            assertEquals(0, mision.progreso(donante));
            assertEquals(100, mision.distanciaAObjetivo(donante));
        }

        @Test
        @DisplayName("una donacion a mitad del objetivo da 50% de progreso")
        void progresoParcial() {
            HabilDonador mision = misionNecesita(10);
            Donante donante = donanteCon(
                    donacion(LocalDate.now(), EstadoDonacion.ENTREGADA, item(5, categoria("Ropa")))
            );

            assertEquals(50, mision.progreso(donante));
            assertEquals(50, mision.distanciaAObjetivo(donante));
        }

        @Test
        @DisplayName("suma los bienes de los items dentro de una misma donacion")
        void sumaItemsDeUnaDonacion() {
            HabilDonador mision = misionNecesita(10);
            Donante donante = donanteCon(
                    donacion(LocalDate.now(), EstadoDonacion.ENTREGADA,
                            item(4, categoria("Ropa")),
                            item(6, categoria("Comida")))
            );

            assertEquals(100, mision.progreso(donante));
        }

        @Test
        @DisplayName("toma la donacion individual con mas bienes, no la suma de todas")
        void tomaElMaximoPorDonacion() {
            HabilDonador mision = misionNecesita(10);
            Donante donante = donanteCon(
                    donacion(LocalDate.now(), EstadoDonacion.ENTREGADA, item(3, categoria("Ropa"))),
                    donacion(LocalDate.now(), EstadoDonacion.ENTREGADA, item(7, categoria("Comida")))
            );

            assertEquals(70, mision.progreso(donante));
        }

        @Test
        @DisplayName("el progreso se topea en 100 aunque se supere el objetivo")
        void progresoTopeadoEn100() {
            HabilDonador mision = misionNecesita(10);
            Donante donante = donanteCon(
                    donacion(LocalDate.now(), EstadoDonacion.ENTREGADA, item(50, categoria("Ropa")))
            );

            assertEquals(100, mision.progreso(donante));
            assertEquals(0, mision.distanciaAObjetivo(donante));
        }

        @Test
        @DisplayName("al alcanzar el 100% chequearProgreso marca la mision COMPLETADA")
        void chequearProgresoCompleta() {
            HabilDonador mision = misionNecesita(10);
            Donante donante = donanteCon(
                    donacion(LocalDate.now(), EstadoDonacion.ENTREGADA, item(10, categoria("Ropa")))
            );

            mision.chequearProgreso(donante);

            assertEquals(EstadoMision.COMPLETADA, mision.getEstado());
        }

        @Test
        @DisplayName("por debajo del 100% chequearProgreso no completa la mision")
        void chequearProgresoNoCompleta() {
            HabilDonador mision = misionNecesita(10);
            Donante donante = donanteCon(
                    donacion(LocalDate.now(), EstadoDonacion.ENTREGADA, item(9, categoria("Ropa")))
            );

            mision.chequearProgreso(donante);

            assertEquals(EstadoMision.EN_CURSO, mision.getEstado());
        }

        @Test
        @DisplayName("una cantidad necesaria <= 0 es invalida")
        void cantidadNecesariaInvalida() {
            HabilDonador mision = new HabilDonador();
            assertThrows(RuntimeException.class, () -> mision.setCantidadBienesNecesaria(0));
            assertThrows(RuntimeException.class, () -> mision.setCantidadBienesNecesaria(-5));
        }
    }

    @Nested
    @DisplayName("Completitud: donaciones de X categorias distintas")
    class CompletitudTest {

        private Completitud misionNecesita(int categorias) {
            Completitud m = new Completitud();
            m.setCantidadCategoriasNecesarias(categorias);
            m.setEstado(EstadoMision.EN_CURSO);
            return m;
        }

        @Test
        @DisplayName("sin donaciones el progreso es 0")
        void sinDonaciones() {
            Completitud mision = misionNecesita(3);
            assertEquals(0, mision.progreso(donanteSinDonaciones()));
        }

        @Test
        @DisplayName("cuenta categorias distintas: 2 de 3 necesarias da 66%")
        void categoriasDistintasParcial() {
            Completitud mision = misionNecesita(3);
            Donante donante = donanteCon(
                    donacion(LocalDate.now(), EstadoDonacion.ENTREGADA, item(1, categoria("Ropa"))),
                    donacion(LocalDate.now(), EstadoDonacion.ENTREGADA, item(1, categoria("Comida")))
            );

            assertEquals(66, mision.progreso(donante));
        }

        @Test
        @DisplayName("las categorias repetidas se cuentan una sola vez")
        void categoriasRepetidasNoSuman() {
            Completitud mision = misionNecesita(3);
            CategoriaBien ropa = categoria("Ropa");
            Donante donante = donanteCon(
                    donacion(LocalDate.now(), EstadoDonacion.ENTREGADA, item(1, ropa)),
                    donacion(LocalDate.now(), EstadoDonacion.ENTREGADA, item(1, ropa))
            );

            assertEquals(33, mision.progreso(donante));
        }

        @Test
        @DisplayName("alcanzar las categorias necesarias da 100% y completa la mision")
        void completaConCategoriasNecesarias() {
            Completitud mision = misionNecesita(3);
            Donante donante = donanteCon(
                    donacion(LocalDate.now(), EstadoDonacion.ENTREGADA,
                            item(1, categoria("Ropa")),
                            item(1, categoria("Comida")),
                            item(1, categoria("Higiene")))
            );

            assertEquals(100, mision.progreso(donante));
            mision.chequearProgreso(donante);
            assertEquals(EstadoMision.COMPLETADA, mision.getEstado());
        }

        @Test
        @DisplayName("el progreso se topea en 100 al superar las categorias necesarias")
        void progresoTopeadoEn100() {
            Completitud mision = misionNecesita(2);
            Donante donante = donanteCon(
                    donacion(LocalDate.now(), EstadoDonacion.ENTREGADA,
                            item(1, categoria("Ropa")),
                            item(1, categoria("Comida")),
                            item(1, categoria("Higiene")))
            );

            assertEquals(100, mision.progreso(donante));
        }

        @Test
        @DisplayName("una cantidad de categorias necesaria <= 0 es invalida")
        void cantidadInvalida() {
            Completitud mision = new Completitud();
            assertThrows(RuntimeException.class, () -> mision.setCantidadCategoriasNecesarias(0));
        }
    }

    @Nested
    @DisplayName("DonacionesExitosas: X donaciones recibidas exitosamente (ENTREGADA)")
    class DonacionesExitosasTest {

        private DonacionesExitosas misionNecesita(int cantidad) {
            DonacionesExitosas m = new DonacionesExitosas();
            m.setCantidadDonacionesExitosasNecesarias(cantidad);
            m.setEstado(EstadoMision.EN_CURSO);
            return m;
        }

        @Test
        @DisplayName("sin donaciones el progreso es 0")
        void sinDonaciones() {
            DonacionesExitosas mision = misionNecesita(2);
            assertEquals(0, mision.progreso(donanteSinDonaciones()));
        }

        @Test
        @DisplayName("solo cuentan las donaciones en estado ENTREGADA")
        void soloCuentaEntregadas() {
            DonacionesExitosas mision = misionNecesita(2);
            Donante donante = donanteCon(
                    donacion(LocalDate.now(), EstadoDonacion.ENTREGADA, item(1, categoria("Ropa"))),
                    donacion(LocalDate.now(), EstadoDonacion.EN_CAMINO, item(1, categoria("Ropa"))),
                    donacion(LocalDate.now(), EstadoDonacion.NO_ASIGNADA, item(1, categoria("Ropa")))
            );

            assertEquals(50, mision.progreso(donante));
        }

        @Test
        @DisplayName("alcanzar las donaciones exitosas necesarias completa la mision")
        void completaConDonacionesExitosas() {
            DonacionesExitosas mision = misionNecesita(2);
            Donante donante = donanteCon(
                    donacion(LocalDate.now(), EstadoDonacion.ENTREGADA, item(1, categoria("Ropa"))),
                    donacion(LocalDate.now(), EstadoDonacion.ENTREGADA, item(1, categoria("Comida")))
            );

            assertEquals(100, mision.progreso(donante));
            mision.chequearProgreso(donante);
            assertEquals(EstadoMision.COMPLETADA, mision.getEstado());
        }

        @Test
        @DisplayName("el progreso se topea en 100 al superar el objetivo")
        void progresoTopeadoEn100() {
            DonacionesExitosas mision = misionNecesita(2);
            Donante donante = donanteCon(
                    donacion(LocalDate.now(), EstadoDonacion.ENTREGADA, item(1, categoria("Ropa"))),
                    donacion(LocalDate.now(), EstadoDonacion.ENTREGADA, item(1, categoria("Comida"))),
                    donacion(LocalDate.now(), EstadoDonacion.ENTREGADA, item(1, categoria("Higiene")))
            );

            assertEquals(100, mision.progreso(donante));
        }
    }

    @Nested
    @DisplayName("Racha: donar durante X meses consecutivos")
    class RachaTest {

        private Racha misionNecesita(int meses) {
            Racha m = new Racha();
            m.setCantidadMesesParaRacha(meses);
            m.setEstado(EstadoMision.EN_CURSO);
            return m;
        }

        private LocalDate haceMeses(int meses) {
            return LocalDate.now().minusMonths(meses).withDayOfMonth(1);
        }

        @Test
        @DisplayName("sin donaciones el progreso es 0 y la distancia 100")
        void sinDonaciones() {
            Racha mision = misionNecesita(3);
            assertEquals(0, mision.progreso(donanteSinDonaciones()));
            assertEquals(100, mision.distanciaAObjetivo(donanteSinDonaciones()));
        }

        @Test
        @DisplayName("una racha de los meses necesarios terminando el mes pasado da 100%")
        void rachaCompleta() {
            Racha mision = misionNecesita(3);
            Donante donante = donanteCon(
                    donacion(haceMeses(3), EstadoDonacion.ENTREGADA, item(1, categoria("Ropa"))),
                    donacion(haceMeses(2), EstadoDonacion.ENTREGADA, item(1, categoria("Ropa"))),
                    donacion(haceMeses(1), EstadoDonacion.ENTREGADA, item(1, categoria("Ropa")))
            );

            assertEquals(100, mision.progreso(donante));
        }

        @Test
        @DisplayName("una racha parcial da progreso proporcional")
        void rachaParcial() {
            Racha mision = misionNecesita(4);
            Donante donante = donanteCon(
                    donacion(haceMeses(2), EstadoDonacion.ENTREGADA, item(1, categoria("Ropa"))),
                    donacion(haceMeses(1), EstadoDonacion.ENTREGADA, item(1, categoria("Ropa")))
            );

            assertEquals(50, mision.progreso(donante));
        }

        @Test
        @DisplayName("se pierde la racha si no se dono el mes pasado")
        void rachaPerdidaPorMesSinDonar() {
            Racha mision = misionNecesita(3);
            Donante donante = donanteCon(
                    donacion(haceMeses(5), EstadoDonacion.ENTREGADA, item(1, categoria("Ropa"))),
                    donacion(haceMeses(4), EstadoDonacion.ENTREGADA, item(1, categoria("Ropa"))),
                    donacion(haceMeses(3), EstadoDonacion.ENTREGADA, item(1, categoria("Ropa")))
            );

            assertEquals(0, mision.progreso(donante));
        }

        @Test
        @DisplayName("una cantidad de meses <= 0 es invalida")
        void cantidadMesesInvalida() {
            Racha mision = new Racha();
            assertThrows(RuntimeException.class, () -> mision.setCantidadMesesParaRacha(0));
            assertThrows(RuntimeException.class, () -> mision.setCantidadMesesParaRacha(-1));
        }
    }

    @Nested
    @DisplayName("Categoria: mision actual y completitud de la categoria")
    class CategoriaTest {

        private Categoria categoriaConMisiones(List<Mision> misiones) {
            Categoria categoria = new Categoria() {};
            categoria.setMisiones(new ArrayList<>(misiones));
            return categoria;
        }

        @Test
        @DisplayName("la mision actual es la primera no completada (orden secuencial)")
        void misionActualEsLaPrimeraNoCompletada() {
            Mision completada = misionEnEstado(EstadoMision.COMPLETADA);
            Mision enCurso = misionEnEstado(EstadoMision.EN_CURSO);
            Mision siguiente = misionEnEstado(EstadoMision.SIN_EMPEZAR);
            Categoria categoria = categoriaConMisiones(List.of(completada, enCurso, siguiente));

            assertSame(enCurso, categoria.misionActual());
        }

        @Test
        @DisplayName("si todas las misiones estan completadas no hay mision actual")
        void sinMisionActualSiTodasCompletadas() {
            Categoria categoria = categoriaConMisiones(List.of(
                    misionEnEstado(EstadoMision.COMPLETADA),
                    misionEnEstado(EstadoMision.COMPLETADA)
            ));

            assertNull(categoria.misionActual());
        }

        @Test
        @DisplayName("al completar todas las misiones se dispara el avance de categoria")
        void completarTodasDisparaAvance() {
            AtomicBoolean avanzo = new AtomicBoolean(false);
            Categoria categoria = new Categoria() {
                @Override
                public void misionesDeCategoriaCompletadas(Donante donante) {
                    avanzo.set(true);
                }
            };
            categoria.setMisiones(new ArrayList<>(List.of(
                    misionEnEstado(EstadoMision.COMPLETADA),
                    misionEnEstado(EstadoMision.COMPLETADA)
            )));

            categoria.chequearCategoria(new Donante());

            assertTrue(avanzo.get());
        }

        @Test
        @DisplayName("con misiones pendientes no se avanza de categoria")
        void noAvanzaConMisionesPendientes() {
            AtomicBoolean avanzo = new AtomicBoolean(false);
            Categoria categoria = new Categoria() {
                @Override
                public void misionesDeCategoriaCompletadas(Donante donante) {
                    avanzo.set(true);
                }
            };
            categoria.setMisiones(new ArrayList<>(List.of(
                    misionEnEstado(EstadoMision.COMPLETADA),
                    misionEnEstado(EstadoMision.EN_CURSO)
            )));

            categoria.chequearCategoria(new Donante());

            assertFalse(avanzo.get());
        }

        @Test
        @DisplayName("una categoria sin misiones no avanza")
        void noAvanzaSinMisiones() {
            AtomicBoolean avanzo = new AtomicBoolean(false);
            Categoria categoria = new Categoria() {
                @Override
                public void misionesDeCategoriaCompletadas(Donante donante) {
                    avanzo.set(true);
                }
            };
            categoria.setMisiones(new ArrayList<>());

            categoria.chequearCategoria(new Donante());

            assertFalse(avanzo.get());
        }
    }

    @Nested
    @DisplayName("Donante: gestion de categorias")
    class DonanteTest {

        @Test
        @DisplayName("agregarCategoria suma la categoria a la lista del donante")
        void agregarCategoria() {
            Donante donante = new Donante();
            donante.setCategorias(new ArrayList<>());

            donante.agregarCategoria(new Colaborador(EstadoCategoria.ACTUAL));

            assertEquals(1, donante.getCategorias().size());
        }
    }

    @Nested
    @DisplayName("Progresion de categorias: subir de categoria al completar las misiones")
    class ProgresionCategoriasTest {

        private Donante donanteConCategoria(Categoria categoria) {
            Donante donante = new Donante();
            donante.setCategorias(new ArrayList<>());
            donante.agregarCategoria(categoria);
            return donante;
        }

        private void completarMisiones(Categoria categoria, int cantidad) {
            List<Mision> misiones = new ArrayList<>();
            for (int i = 0; i < cantidad; i++) {
                misiones.add(misionEnEstado(EstadoMision.COMPLETADA));
            }
            categoria.setMisiones(misiones);
        }

        @Test
        @DisplayName("completar Colaborador agrega la categoria Sostenedor al donante")
        void colaboradorAvanzaASostenedor() {
            Colaborador colaborador = new Colaborador(EstadoCategoria.ACTUAL);
            Donante donante = donanteConCategoria(colaborador);
            completarMisiones(colaborador, 2);

            colaborador.chequearCategoria(donante);

            assertEquals(2, donante.getCategorias().size());
            assertInstanceOf(Sostenedor.class, donante.getCategorias().get(1));
        }

        @Test
        @DisplayName("completar Sostenedor agrega la categoria Transformador al donante")
        void sostenedorAvanzaATransformador() {
            Sostenedor sostenedor = new Sostenedor(EstadoCategoria.ACTUAL);
            Donante donante = donanteConCategoria(sostenedor);
            completarMisiones(sostenedor, 2);

            sostenedor.chequearCategoria(donante);

            assertEquals(2, donante.getCategorias().size());
            assertInstanceOf(Transformador.class, donante.getCategorias().get(1));
        }

        @Test
        @DisplayName("Transformador es la ultima categoria y no agrega ninguna nueva")
        void transformadorNoAvanza() {
            Transformador transformador = new Transformador(EstadoCategoria.ACTUAL);
            Donante donante = donanteConCategoria(transformador);
            completarMisiones(transformador, 2);

            transformador.chequearCategoria(donante);

            assertEquals(1, donante.getCategorias().size());
        }

        @Test
        @DisplayName("con misiones pendientes no se sube de categoria")
        void noAvanzaConMisionesPendientes() {
            Colaborador colaborador = new Colaborador(EstadoCategoria.ACTUAL);
            Donante donante = donanteConCategoria(colaborador);
            colaborador.setMisiones(new ArrayList<>(List.of(
                    misionEnEstado(EstadoMision.COMPLETADA),
                    misionEnEstado(EstadoMision.EN_CURSO)
            )));

            colaborador.chequearCategoria(donante);

            assertEquals(1, donante.getCategorias().size());
        }
    }
}
