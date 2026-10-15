package ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Medidas del bulto de una donación segmentada, en metros.
// Las usa el Servicio de Logística para planificar la carga de los camiones.
@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Dimensiones {
    @Column(name = "alto_m")
    private Double alto;
    @Column(name = "ancho_m")
    private Double ancho;
    @Column(name = "profundidad_m")
    private Double profundidad;

    // Volumen en m³
    public Double getVolumen() {
        if (alto == null || ancho == null || profundidad == null) return null;
        return alto * ancho * profundidad;
    }
}
