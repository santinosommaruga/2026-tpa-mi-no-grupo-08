package ar.edu.utn.frba.ddsi.donaciones.utils;

import ar.edu.utn.frba.ddsi.donaciones.dto.donante.importacion.ImportacionTareaDTO;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ImportacionTareaInternal {
    private String id;
    private String nombreArchivo;
    private String diskPath;
    private Long filasProcesadas;
    private Long totalFilas;
    private Integer porcentaje;
    private String estado;
    private String fechaCreacion;

    public ImportacionTareaInternal(String id, String nombreArchivo, String diskPath,
                                    Long filasProcesadas, Long totalFilas, Integer porcentaje,
                                    String estado, String fechaCreacion) {
        this.id = id;
        this.nombreArchivo = nombreArchivo;
        this.diskPath = diskPath;
        this.filasProcesadas = filasProcesadas;
        this.totalFilas = totalFilas;
        this.porcentaje = porcentaje;
        this.estado = estado;
        this.fechaCreacion = fechaCreacion;
    }

    public ImportacionTareaDTO toDTO() {
        return new ImportacionTareaDTO(
                id, nombreArchivo, filasProcesadas, totalFilas, porcentaje, estado, fechaCreacion
        );
    }
}
