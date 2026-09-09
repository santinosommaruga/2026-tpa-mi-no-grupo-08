package ar.edu.utn.frba.ddsi.donaciones.dto.donacion.asignaciones;

public record ConfiguracionPesosSemanticos(
    double pesoTextual,   // a1
    double pesoVolumen,   // a2
    double pesoTipo       // a3
) {
  /**
   * Valida que la suma de los pesos sea exactamente 100% (1.0).
   * Uso un pequeño margen de tolerancia (0.0001) por la pérdida de precisión de los doubles.
   */
  public boolean esValida() {
    double suma = pesoTextual + pesoVolumen + pesoTipo;
    return Math.abs(suma - 1.0) < 0.0001;
  }
}
