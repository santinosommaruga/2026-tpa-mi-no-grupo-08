package ar.edu.utn.frba.ddsi.frontendserver.dto.logistica;

import java.time.Duration;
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

    // Mientras la ruta no salió, los horarios se muestran como si saliera ahora: el planificador los calcula
    // desde el inicio de la jornada (09:00) y, al tocar "Iniciar", logística los corre a la hora real de salida
    public String horaInicio() {
        return horaLocal(horaInicioEstimada, corrimiento());
    }

    public String horaFin() {
        return horaLocal(horaFinEstimada, corrimiento());
    }

    public String horaLlegada(ParadaDTO parada) {
        return horaLocal(parada.horaLlegadaEstimada(), corrimiento());
    }

    private Duration corrimiento() {
        Instant inicio = instante(horaInicioEstimada);
        if (!planificada() || inicio == null) return Duration.ZERO;
        return Duration.between(inicio, Instant.now());
    }

    private static String horaLocal(String instante, Duration corrimiento) {
        Instant hora = instante(instante);
        return hora == null ? horaLocal(instante) : HORA.format(hora.plus(corrimiento).atZone(ZONA));
    }

    private static Instant instante(String texto) {
        if (texto == null || texto.isBlank()) return null;
        try {
            return Instant.parse(texto);
        } catch (DateTimeParseException e) {
            return null;
        }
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