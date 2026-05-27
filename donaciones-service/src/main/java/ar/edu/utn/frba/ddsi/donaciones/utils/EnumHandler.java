package ar.edu.utn.frba.ddsi.donaciones.utils;

import ar.edu.utn.frba.ddsi.donaciones.exceptions.ConflictException;

import java.text.Normalizer;
import java.util.EnumSet;

public class EnumHandler {

    // buscando la manera de ahorrar un poco de codigo al checkear enums
    // encontre esto https://stackoverflow.com/questions/71928524/check-whether-the-given-string-matches-the-name-of-an-enum-element-and-return-th
    // lo adapto a la solucion
    public static <T extends Enum<T>> T getEnumValueOrThrow(Class<T> tipoEnum,
                                                                       String valor) {

        // Esto lo saque de https://stackoverflow.com/questions/3322152/is-there-a-way-to-get-rid-of-accents-and-convert-a-whole-string-to-regular-lette
        String valor_normalizado = Normalizer.normalize(valor, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return EnumSet.allOf(tipoEnum).stream()
                .filter(element -> element.name().equalsIgnoreCase(valor_normalizado))
                .findFirst()
                .orElseThrow(() -> new ConflictException("No se encontró el " + valor + " en el enum. Esperaba: " + EnumSet.allOf(tipoEnum).toString()));
    }

}
