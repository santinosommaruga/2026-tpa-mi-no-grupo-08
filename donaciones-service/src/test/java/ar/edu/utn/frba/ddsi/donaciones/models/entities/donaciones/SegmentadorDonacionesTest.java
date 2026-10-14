package ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.TipoBienEnum;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Unidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.Donante;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Slf4j
public class SegmentadorDonacionesTest {

  private SegmentadorDonaciones segmentador;

  private Subcategoria alimentosSecos;
  private Subcategoria lacteos;
  private Subcategoria vestimenta;
  private Subcategoria mobiliario;

  private Donante donante;

  @BeforeEach
  public void setUp() {
    this.segmentador = new SegmentadorDonaciones();

    Categoria catAlimentos = new Categoria(1L, "Alimentos");
    Categoria catRopa = new Categoria(2L, "Ropa");
    Categoria catMuebles = new Categoria(3L, "Mobiliario");

    this.alimentosSecos = new Subcategoria(10L, "Alimentos Secos", catAlimentos, Unidad.KILOGRAMOS);
    this.lacteos = new Subcategoria(12L, "Lácteos", catAlimentos, Unidad.LITROS);
    this.vestimenta = new Subcategoria(20L, "Vestimenta", catRopa, Unidad.UNIDADES);
    this.mobiliario = new Subcategoria(30L, "Mobiliario", catMuebles, Unidad.UNIDADES);

    this.donante = new Donante();
    this.donante.setId(1L);
    this.donante.setNombreORazonSocial("Fundación Donante Test");
  }

  // --- MÉTODOS AUXILIARES ---
  // El Bien actúa únicamente como etiqueta / definición de catálogo (sin vencimiento ni estado de uso).
  private Bien crearBien(Long id, String descripcion, Subcategoria subcategoria, TipoBienEnum tipoBien) {
    return new Bien(id, subcategoria, descripcion, tipoBien);
  }

  // La condición específica (cantidad, vencimiento, nuevo/usado) pertenece al ItemDonacion.
  private ItemDonacion crearItemNormal(Long id, Bien bien, Double cantidad) {
    return new ItemDonacion(id, bien, cantidad, null, null, "/uploads/items/item_" + id + ".jpg");
  }

  private ItemDonacion crearItemPerecedero(Long id, Bien bien, Double cantidad, LocalDate fechaVencimiento) {
    return new ItemDonacion(id, bien, cantidad, null, fechaVencimiento, "/uploads/items/item_" + id + ".jpg");
  }

  private ItemDonacion crearItemConEstadoUso(Long id, Bien bien, Double cantidad, Boolean usado) {
    return new ItemDonacion(id, bien, cantidad, usado, null, "/uploads/items/item_" + id + ".jpg");
  }

  @Test
  @DisplayName("Carga única con múltiples bienes: debe segmentar automáticamente por subcategoría, vencimiento y estado de uso")
  public void testCargaUnicaDeBienes_DebeSegmentarAutomaticamentePorSubcategoriaYCondiciones() {
    // =========================================================================
    // ARRANGE: Carga única de múltiples bienes con diferentes naturalezas
    // =========================================================================
    LocalDate hoy = LocalDate.now();
    LocalDate vencePronto = hoy.plusDays(7);
    LocalDate venceTarde = hoy.plusMonths(6);

    // 1. Bienes Normales (Alimentos Secos - Unidad KILOGRAMOS)
    Bien fideos = crearBien(1L, "Tallarines Marolio 500g", alimentosSecos, TipoBienEnum.NORMAL);
    Bien arroz = crearBien(2L, "Arroz Lucchetti 1kg", alimentosSecos, TipoBienEnum.NORMAL);

    ItemDonacion itemFideos = crearItemNormal(101L, fideos, 5.0);
    ItemDonacion itemArroz = crearItemNormal(102L, arroz, 3.0);

    // 2. Bienes Perecederos (Lácteos - Unidad LITROS)
    Bien lecheEntera = crearBien(3L, "Leche Entera Larga Vida 1L", lacteos, TipoBienEnum.PERECEDERO);
    Bien lecheDescremada = crearBien(4L, "Leche Descremada 1L", lacteos, TipoBienEnum.PERECEDERO);

    ItemDonacion lechePronto1 = crearItemPerecedero(103L, lecheEntera, 4.0, vencePronto);
    ItemDonacion lechePronto2 = crearItemPerecedero(104L, lecheDescremada, 2.0, vencePronto); // Misma fecha -> agrupa con lechePronto1
    ItemDonacion lecheTarde = crearItemPerecedero(105L, lecheEntera, 10.0, venceTarde);       // Distinta fecha -> genera otra donación

    // 3. Bienes con Estado de Uso Relevante (Mobiliario - Unidad UNIDADES)
    Bien mesa = crearBien(5L, "Mesa de comedor rectangular", mobiliario, TipoBienEnum.ESTADO_USO);
    Bien silla = crearBien(6L, "Silla de madera", mobiliario, TipoBienEnum.ESTADO_USO);

    ItemDonacion mesaNueva = crearItemConEstadoUso(106L, mesa, 1.0, false);  // NUEVA
    ItemDonacion sillasNuevas = crearItemConEstadoUso(107L, silla, 4.0, false); // NUEVAS -> agrupa con mesaNueva
    ItemDonacion sillasUsadas = crearItemConEstadoUso(108L, silla, 2.0, true);  // USADAS -> donación separada

    // 4. Bienes con Estado de Uso Relevante (Vestimenta - Unidad UNIDADES)
    Bien campera = crearBien(7L, "Campera de abrigo polar", vestimenta, TipoBienEnum.ESTADO_USO);
    ItemDonacion camperasUsadas = crearItemConEstadoUso(109L, campera, 3.0, true); // USADAS -> subcategoría diferente a mobiliario

    // Carga única dentro del sistema
    Donacion cargaUnica = new Donacion(
        99L,
        this.donante,
        hoy,
        "Carga única general de donaciones comunitarias",
        new ArrayList<>(List.of(
            itemFideos, itemArroz,
            lechePronto1, lechePronto2, lecheTarde,
            mesaNueva, sillasNuevas, sillasUsadas,
            camperasUsadas
        ))
    );

    // =========================================================================
    // ACT: El sistema realiza automáticamente la segmentación interna
    // =========================================================================
    List<DonacionSegmentada> resultado = segmentador.segmentarDonacion(cargaUnica);

    log.info("=== RESULTADO SEGMENTACIÓN CARGA ÚNICA ===");
    resultado.forEach(ds -> log.info("Donación Segmentada: Subcategoría={}, Cantidad={} {}, Items={}",
        ds.getSubcategoria().getNombre(), ds.getCantidad(), ds.getUnidad(), ds.getItemsADonar().size()));

    // =========================================================================
    // ASSERT: Validación de que cada donación resultante es una unidad mínima
    // asociada a una única subcategoría y separada según sus condiciones
    // =========================================================================
    assertEquals(6, resultado.size(), "Deberían generarse exactamente 6 donaciones segmentadas independientes");

    // Verificar que toda donación resultante tiene asociada una única subcategoría
    assertTrue(resultado.stream().allMatch(ds -> ds.getSubcategoria() != null));

    // 1) Validar grupo Alimentos Secos
    DonacionSegmentada segSecos = resultado.stream()
        .filter(ds -> ds.getSubcategoria().equals(alimentosSecos))
        .findFirst().orElse(null);
    assertNotNull(segSecos);
    assertEquals(8.0, segSecos.getCantidad(), "La cantidad total de Alimentos Secos debe ser 5 + 3 = 8");
    assertEquals(2, segSecos.getItemsADonar().size());
    assertEquals(Unidad.KILOGRAMOS, segSecos.getUnidad());

    // 2) Validar grupos de Lácteos (separados por vencimiento)
    List<DonacionSegmentada> segLacteos = resultado.stream()
        .filter(ds -> ds.getSubcategoria().equals(lacteos))
        .toList();
    assertEquals(2, segLacteos.size(), "Debe haber 2 donaciones segmentadas de lácteos por diferencia de vencimiento");

    DonacionSegmentada segLacteosPronto = segLacteos.stream()
        .filter(ds -> ds.getCantidad().equals(6.0))
        .findFirst().orElse(null);
    assertNotNull(segLacteosPronto, "Debe existir la donación segmentada de lácteos lote pronto (4 + 2 = 6 L)");
    assertEquals(2, segLacteosPronto.getItemsADonar().size());

    DonacionSegmentada segLacteosTarde = segLacteos.stream()
        .filter(ds -> ds.getCantidad().equals(10.0))
        .findFirst().orElse(null);
    assertNotNull(segLacteosTarde, "Debe existir la donación segmentada de lácteos lote tarde (10 L)");
    assertEquals(1, segLacteosTarde.getItemsADonar().size());

    // 3) Validar grupos de Mobiliario (separados por nuevo/usado)
    List<DonacionSegmentada> segMobiliario = resultado.stream()
        .filter(ds -> ds.getSubcategoria().equals(mobiliario))
        .toList();
    assertEquals(2, segMobiliario.size(), "Debe haber 2 donaciones segmentadas de mobiliario (nuevos vs usados)");

    DonacionSegmentada segMobiliarioNuevo = segMobiliario.stream()
        .filter(ds -> ds.getCantidad().equals(5.0))
        .findFirst().orElse(null);
    assertNotNull(segMobiliarioNuevo, "Debe existir la donación segmentada de mobiliario nuevo (1 mesa + 4 sillas = 5)");
    assertEquals(2, segMobiliarioNuevo.getItemsADonar().size());

    DonacionSegmentada segMobiliarioUsado = segMobiliario.stream()
        .filter(ds -> ds.getCantidad().equals(2.0))
        .findFirst().orElse(null);
    assertNotNull(segMobiliarioUsado, "Debe existir la donación segmentada de mobiliario usado (2 sillas)");
    assertEquals(1, segMobiliarioUsado.getItemsADonar().size());

    // 4) Validar grupo Vestimenta (subcategoría independiente)
    DonacionSegmentada segVestimenta = resultado.stream()
        .filter(ds -> ds.getSubcategoria().equals(vestimenta))
        .findFirst().orElse(null);
    assertNotNull(segVestimenta, "Debe existir la donación segmentada de vestimenta");
    assertEquals(3.0, segVestimenta.getCantidad());
    assertEquals(1, segVestimenta.getItemsADonar().size());
  }

  @Test
  @DisplayName("Bienes normales de la misma subcategoría deben agruparse sumando sus cantidades")
  public void testSegmentarBienesNormalesDeMismaSubcategoria_DebeAgruparlos() {
    // Arrange: el Bien es la etiqueta; el ItemDonacion tiene la cantidad
    Bien fideos = crearBien(1L, "Tallarines Marolio", alimentosSecos, TipoBienEnum.NORMAL);
    Bien arroz = crearBien(2L, "Moñitos Lucchetti", alimentosSecos, TipoBienEnum.NORMAL);

    ItemDonacion item1 = crearItemNormal(101L, fideos, 5.0);
    ItemDonacion item2 = crearItemNormal(102L, arroz, 3.0);

    Donacion donacionMesa = new Donacion(90L, this.donante, LocalDate.now(), "Donación de secos", new ArrayList<>(List.of(item1, item2)));

    // Act
    List<DonacionSegmentada> resultado = segmentador.segmentarDonacion(donacionMesa);

    // Assert
    assertEquals(1, resultado.size(), "Debería haber una sola donación segmentada para bienes normales compatibles");
    assertEquals(alimentosSecos, resultado.getFirst().getSubcategoria());
    assertEquals(8.0, resultado.getFirst().getCantidad(), "La cantidad total debería ser la suma de ambos ítems (5 + 3 = 8)");
    assertEquals(2, resultado.getFirst().getItemsADonar().size(), "Debería contener ambos ítems de donación");
  }

  @Test
  @DisplayName("Bienes perecederos con distinta fecha de vencimiento deben generar donaciones separadas")
  public void testSegmentarBienesPerecederosConDistintoVencimiento_DebeSepararlos() {
    // Arrange: el vencimiento está en cada ItemDonacion individual
    LocalDate hoy = LocalDate.now();
    LocalDate vencePronto = hoy.plusDays(5);
    LocalDate venceTarde = hoy.plusMonths(6);

    Bien leche = crearBien(3L, "Leche Entera La Serenísima", lacteos, TipoBienEnum.PERECEDERO);

    ItemDonacion item1 = crearItemPerecedero(103L, leche, 2.0, vencePronto);
    ItemDonacion item2 = crearItemPerecedero(104L, leche, 4.0, venceTarde);

    Donacion donacionLacteos = new Donacion(87L, this.donante, hoy, "Donación de lácteos con diferentes vencimientos", new ArrayList<>(List.of(item1, item2)));

    // Act
    List<DonacionSegmentada> resultado = segmentador.segmentarDonacion(donacionLacteos);

    // Assert
    assertEquals(2, resultado.size(), "Debe haber separado los productos perecederos por fecha de vencimiento");
  }

  @Test
  @DisplayName("Bienes perecederos con la misma fecha de vencimiento deben agruparse")
  public void testSegmentarBienesPerecederosConMismoVencimiento_DebeAgruparlos() {
    // Arrange
    LocalDate hoy = LocalDate.now();
    LocalDate fechaVencimiento = hoy.plusDays(10);

    Bien lecheA = crearBien(3L, "Leche Entera", lacteos, TipoBienEnum.PERECEDERO);
    Bien lecheB = crearBien(4L, "Leche Descremada", lacteos, TipoBienEnum.PERECEDERO);

    ItemDonacion item1 = crearItemPerecedero(103L, lecheA, 2.0, fechaVencimiento);
    ItemDonacion item2 = crearItemPerecedero(104L, lecheB, 4.0, fechaVencimiento);

    Donacion donacionLacteos = new Donacion(88L, this.donante, hoy, "Lácteos con mismo vencimiento", new ArrayList<>(List.of(item1, item2)));

    // Act
    List<DonacionSegmentada> resultado = segmentador.segmentarDonacion(donacionLacteos);

    // Assert
    assertEquals(1, resultado.size(), "Debe agrupar productos perecederos que comparten fecha de vencimiento");
    assertEquals(6.0, resultado.getFirst().getCantidad(), "La cantidad total debe ser 2 + 4 = 6");
    assertEquals(lacteos, resultado.getFirst().getSubcategoria());
  }

  @Test
  @DisplayName("Bienes con estado de uso relevante (vestimenta/mobiliario) deben separar artículos nuevos de usados")
  public void testSegmentarBienesConDistintoEstadoUso_DebeSepararlos() {
    // Arrange: el estado de uso (nuevo/usado) está consignado en el ItemDonacion
    Bien camperaJean = crearBien(5L, "Campera de jean", vestimenta, TipoBienEnum.ESTADO_USO);
    Bien camperaAbrigo = crearBien(6L, "Campera de abrigo nueva", vestimenta, TipoBienEnum.ESTADO_USO);

    ItemDonacion itemUsado = crearItemConEstadoUso(105L, camperaJean, 1.0, true);   // Usado
    ItemDonacion itemNuevo = crearItemConEstadoUso(106L, camperaAbrigo, 2.0, false); // Nuevo

    Donacion donacionRopa = new Donacion(1L, this.donante, LocalDate.now(), "Prendas de vestir varias", new ArrayList<>(List.of(itemUsado, itemNuevo)));

    // Act
    List<DonacionSegmentada> resultado = segmentador.segmentarDonacion(donacionRopa);

    // Assert
    assertEquals(2, resultado.size(), "Debe separar las prendas usadas de las nuevas para su correcta evaluación y asignación");
  }

  @Test
  @DisplayName("Bienes con estado de uso relevante que coinciden en su condición deben agruparse")
  public void testSegmentarBienesConMismoEstadoUso_DebeAgruparlos() {
    // Arrange: ambos ítems son nuevos
    Bien mesa = crearBien(5L, "Mesa de trabajo", mobiliario, TipoBienEnum.ESTADO_USO);
    Bien silla = crearBien(6L, "Silla ergonómica", mobiliario, TipoBienEnum.ESTADO_USO);

    ItemDonacion itemMesa = crearItemConEstadoUso(107L, mesa, 1.0, false);  // Nuevo
    ItemDonacion itemSilla = crearItemConEstadoUso(108L, silla, 4.0, false); // Nuevo

    Donacion donacionMuebles = new Donacion(2L, this.donante, LocalDate.now(), "Mobiliario nuevo de oficina", new ArrayList<>(List.of(itemMesa, itemSilla)));

    // Act
    List<DonacionSegmentada> resultado = segmentador.segmentarDonacion(donacionMuebles);

    // Assert
    assertEquals(1, resultado.size(), "Debe agrupar artículos del mismo estado de uso (nuevos)");
    assertEquals(5.0, resultado.getFirst().getCantidad(), "La cantidad total debe ser 1 + 4 = 5");
    assertEquals(mobiliario, resultado.getFirst().getSubcategoria());
  }

  @Test
  @DisplayName("Bienes de distintas subcategorías deben constituir siempre donaciones independientes asociadas a una única subcategoría")
  public void testSegmentarBienesDeDistintaSubcategoria_DebenConstituirUnidadesMinimasSeparadas() {
    // Arrange: ítems de distintas subcategorías (Alimentos Secos vs Vestimenta)
    Bien fideos = crearBien(1L, "Tallarines Marolio", alimentosSecos, TipoBienEnum.NORMAL);
    Bien campera = crearBien(5L, "Campera de abrigo", vestimenta, TipoBienEnum.ESTADO_USO);

    ItemDonacion itemFideos = crearItemNormal(101L, fideos, 4.0);
    ItemDonacion itemCampera = crearItemConEstadoUso(105L, campera, 1.0, false);

    Donacion donacionMixta = new Donacion(3L, this.donante, LocalDate.now(), "Donación mixta", new ArrayList<>(List.of(itemFideos, itemCampera)));

    // Act
    List<DonacionSegmentada> resultado = segmentador.segmentarDonacion(donacionMixta);

    // Assert
    assertEquals(2, resultado.size(), "Cada subcategoría debe constituir una unidad mínima de asignación separada");
    assertTrue(resultado.stream().allMatch(ds -> ds.getSubcategoria().equals(alimentosSecos) || ds.getSubcategoria().equals(vestimenta)));
  }
}
