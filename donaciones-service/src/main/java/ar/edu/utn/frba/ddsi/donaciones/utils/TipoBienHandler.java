package ar.edu.utn.frba.ddsi.donaciones.utils;

import ar.edu.utn.frba.ddsi.donaciones.dto.bienes.tipoBien.BienesSegunTipoBienRequest;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ConflictException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.tipos.TipoBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.tipos.TipoEstadoUso;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.tipos.TipoNormal;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.tipos.TipoPerecedero;

import java.text.Normalizer;
import java.time.LocalDate;

public class TipoBienHandler {
    public static TipoBien getTipoBienOrThrow(BienesSegunTipoBienRequest tipoBienData, LocalDate fechaVencimiento, Boolean usado) {
        String tipoBien_normalizado = Normalizer.normalize(tipoBienData.tipoBien(), Normalizer.Form.NFD).replaceAll("\\p{M}", "").toUpperCase().trim();
        return switch (tipoBien_normalizado) {
            case "PERECEDERO" -> new TipoPerecedero(fechaVencimiento);
            case "NORMAL" -> new TipoNormal();
            case "ESTADO_USO" -> new TipoEstadoUso(usado);
            default -> throw new ConflictException("El Tipo de Bien no es ni Perecedero, ni Estado de Uso, ni Normal");
        };
    }
    public static BienesSegunTipoBienRequest getTipoBienDataOrThrow(TipoBien tipoBien) {
        return switch (tipoBien) {
            case TipoPerecedero perecedero -> new BienesSegunTipoBienRequest("PERECEDERO", perecedero.getFechaDeExpiracion(), null);
            case TipoNormal normal -> new BienesSegunTipoBienRequest("NORMAL", null, null);
            case TipoEstadoUso estadoUso -> new BienesSegunTipoBienRequest("ESTADO_USO", null, estadoUso.isEstaUsado());
            default -> throw new ConflictException("El Tipo de Bien no es ni Perecedero, ni Estado de Uso, ni Normal");
        };
    }
}
