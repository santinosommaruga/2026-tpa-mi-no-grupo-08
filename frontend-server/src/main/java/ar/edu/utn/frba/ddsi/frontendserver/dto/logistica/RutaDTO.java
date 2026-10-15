package ar.edu.utn.frba.ddsi.frontendserver.dto.logistica;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

// Ruta de un camión (/logisticas-service/rutas). estado: PLANIFICADA | EN_CURSO | FINALIZADA
public record RutaDTO(
        String id,
        String patenteCamion,
        LocalDate fecha,
        String estado,
        String origen,
        List<ParadaDTO> paradas,
        PosicionDTO posicionActual,
        LocalDateTime ultimaActualizacion
) {
    public record ParadaDTO(Integer numero, String codigoEntrega, String idEntrega, String horaLlegadaEstimada) {
    }

    public record PosicionDTO(Double latitud, Double longitud) {
    }

    public boolean enCurso() {
        return "EN_CURSO".equals(estado);
    }

    public boolean ocupaAlCamion() {
        return "PLANIFICADA".equals(estado) || "EN_CURSO".equals(estado);
    }
}
