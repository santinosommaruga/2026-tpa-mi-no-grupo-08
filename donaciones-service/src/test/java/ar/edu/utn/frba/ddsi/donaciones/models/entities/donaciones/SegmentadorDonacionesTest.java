package ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones;

import static org.junit.jupiter.api.Assertions.assertEquals;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.TipoEstadoUso;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.TipoNormal;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.TipoPerecedero;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Unidad;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j // <-- Agregamos esta anotación de Lombok. Te crea la variable estática 'log' automáticamente.
public class SegmentadorDonacionesTest {
  private SegmentadorDonaciones segmentador;
  private Subcategoria fideosSecos;
  private Subcategoria leches;
  private Subcategoria abrigo;

  @BeforeEach
  public void setUp() {
    this.segmentador = new SegmentadorDonaciones();

    Categoria catAlimentos = new Categoria(1L, "Alimentos");
    Categoria catRopa = new Categoria(2L, "Ropa");

    this.fideosSecos = new Subcategoria(10L, "Alimentos Secos", catAlimentos);
    this.leches = new Subcategoria(12L, "Leches", catAlimentos);
    this.abrigo = new Subcategoria(20L, "Abrigo", catRopa);
  }

  @Test
  public void testSegmentarBienesNormalesDeMismaSubcategoria_DebeAgruparlos() {
    // Arrange
    Bien fideos = new Bien(1L, "Tallarines Marolio", "path/foto1", fideosSecos, new TipoNormal());
    Bien arroz = new Bien(2L, "Moñitos Lucchetti", "path/foto2", fideosSecos, new TipoNormal());

    ItemDonacion item1 = new ItemDonacion(101L, fideos, 5, Unidad.KILOGRAMO);
    ItemDonacion item2 = new ItemDonacion(102L, arroz, 3, Unidad.KILOGRAMO);

    Donacion donacionMesa = new Donacion(90L, LocalDateTime.now(), "descripcion", EstadoDonacion.NO_ASIGNADA);
    donacionMesa.agregarItemDonacion(item1);
    donacionMesa.agregarItemDonacion(item2);

    // Act
    List<DonacionSegmentada> resultado = segmentador.segmentarDonacion(donacionMesa);

    // --- LOGS ---
    log.info("TEST: Bienes Normales de la Misma Subcategoría");
    log.info("DONACIÓN ORIGINAL: {}", donacionMesa);
    log.info("RESULTADO SEGMENTADO: {}", resultado);

    // Assert
    assertEquals(1, resultado.size(), "Debería haber una sola donación segmentada para bienes normales compatibles");
    assertEquals(fideosSecos, resultado.getFirst().getSubcategoria());
    assertEquals(8.0f, resultado.getFirst().getCantidad(), "La cantidad total debería ser la suma de ambos ítems (5 + 3)");
  }

  @Test
  public void testSegmentarBienesPerecederosConDistintoVencimiento_DebeSepararlos() {
    // Arrange
    LocalDate hoy = LocalDate.now();
    TipoPerecedero vencePronto = new TipoPerecedero();
    vencePronto.setFechaDeExpiracion(hoy.plusDays(5));

    TipoPerecedero venceTarde = new TipoPerecedero();
    venceTarde.setFechaDeExpiracion(hoy.plusMonths(6));

    Bien lecheVencePronto = new Bien(3L, "Leche Entera A", "path/foto", leches, vencePronto);
    Bien lecheVenceTarde = new Bien(4L, "Leche Entera B", "path/foto", leches, venceTarde);

    ItemDonacion item1 = new ItemDonacion(103L, lecheVencePronto, 2, Unidad.LITRO);
    ItemDonacion item2 = new ItemDonacion(104L, lecheVenceTarde, 4, Unidad.LITRO);

    Donacion donacionLacteos = new Donacion(87L, LocalDateTime.now(), "descripcion", EstadoDonacion.NO_ASIGNADA);
    donacionLacteos.agregarItemDonacion(item1);
    donacionLacteos.agregarItemDonacion(item2);

    // Act
    List<DonacionSegmentada> resultado = segmentador.segmentarDonacion(donacionLacteos);

    // --- LOGS ---
    log.info("TEST: Bienes Perecederos con Distinto Vencimiento");
    log.info("DONACIÓN ORIGINAL: {}", donacionLacteos);
    log.info("RESULTADO SEGMENTADO: {}", resultado);

    // Assert
    assertEquals(2, resultado.size(), "Debería haber separado los productos perecederos por fecha de vencimiento");
  }

  @Test
  public void testSegmentarBienesConDistintoEstadoUso_DebeSepararlos() {
    // Arrange
    TipoEstadoUso tipoUsado = new TipoEstadoUso();
    tipoUsado.setEstaUsado(true);

    TipoEstadoUso tipoNuevo = new TipoEstadoUso();
    tipoNuevo.setEstaUsado(false);

    Bien camperaUsada = new Bien(5L, "Campera de jean", "path/foto", abrigo, tipoUsado);
    Bien camperaNueva = new Bien(6L, "Campera de abrigo nueva", "path/foto", abrigo, tipoNuevo);

    ItemDonacion item1 = new ItemDonacion(105L, camperaUsada, 1, Unidad.UNIDAD);
    ItemDonacion item2 = new ItemDonacion(106L, camperaNueva, 2, Unidad.UNIDAD);

    Donacion donacionRopa = new Donacion(1L, LocalDateTime.now(), "descripcion", EstadoDonacion.NO_ASIGNADA);
    donacionRopa.agregarItemDonacion(item1);
    donacionRopa.agregarItemDonacion(item2);

    // Act
    List<DonacionSegmentada> resultado = segmentador.segmentarDonacion(donacionRopa);

    // --- LOGS ---
    log.info("TEST: Bienes con Distinto Estado de Uso");
    log.info("DONACIÓN ORIGINAL: {}", donacionRopa);
    log.info("RESULTADO SEGMENTADO: {}", resultado);

    // Assert
    assertEquals(2, resultado.size(), "Debería haber separado las prendas usadas de las nuevas");
  }
}
