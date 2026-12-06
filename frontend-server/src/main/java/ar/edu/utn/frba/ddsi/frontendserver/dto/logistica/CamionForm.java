package ar.edu.utn.frba.ddsi.frontendserver.dto.logistica;

import lombok.Data;
import lombok.NoArgsConstructor;

// Formulario de alta y edición de camión
@Data
@NoArgsConstructor
public class CamionForm {
    private String id;
    private String patente;
    private Double capacidadCarga;   // kg
    private Double capacidadVolumen; // m³
    private Double altura;           // m
    private Long idChofer;

    public CamionDTO toDTO() {
        return new CamionDTO(id, patente == null ? null : patente.trim().toUpperCase(), capacidadVolumen, altura, capacidadCarga, idChofer);    }
}
