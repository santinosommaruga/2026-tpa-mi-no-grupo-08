package ar.edu.utn.frba.ddsi.frontendserver.dto.logistica;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public record HojaDeRutaDTO(
        String idRuta,
        String patenteCamion,
        Long idChofer,
        LocalDate fecha,
        String estado,
        String origen,
        RutaDTO.PosicionDTO posicionDeposito,
        Double distanciaTotalKm,
        Integer duracionTotalMins,
        String horaInicioEstimada,
        String horaFinEstimada,
        RutaDTO.PosicionDTO posicionActual,
        LocalDateTime ultimaActualizacion,
        List<ParadaDTO> paradas
) {
    private static final ZoneId ZONA = ZoneId.of("America/Argentina/Buenos_Aires");
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    public record ParadaDTO(
            Integer numero,
            String horaLlegadaEstimada,
            String idEntrega,
            String codigoEntrega,
            String estadoEntrega,
            Long idDonacion,
            Long idEntidadBeneficiaria,
            String direccion,
            Double latitud,
            Double longitud,
            String motivoNoEntrega
    ) {
        public String hora() {
            return horaLocal(horaLlegadaEstimada);
        }
    }

    public boolean planificada() {
        return "PLANIFICADA".equals(estado);
    }

    public boolean enCurso() {
        return "EN_CURSO".equals(estado);
    }

    public String horaInicio() {
        return horaLocal(horaInicioEstimada);
    }

    public String horaFin() {
        return horaLocal(horaFinEstimada);
    }

    static String horaLocal(String instante) {
        if (instante == null || instante.isBlank()) {
            return "-";
        }
        try {
            return HORA.format(Instant.parse(instante).atZone(ZONA));
        } catch (DateTimeParseException e) {
            return instante;
        }
    }
}