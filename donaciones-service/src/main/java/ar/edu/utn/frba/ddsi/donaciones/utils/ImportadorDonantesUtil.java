package ar.edu.utn.frba.ddsi.donaciones.utils;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.factory.DonanteFactory;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

@NoArgsConstructor
@Component
public class ImportadorDonantesUtil {

    public Long obtenerCantidadDonantes(String pathArchivo) {
        Long cantidad = 0L;
        try (Stream<String> lineas = Files.lines(Paths.get(pathArchivo))) {
            cantidad = lineas.filter(l -> l != null && !l.isBlank()).count();
        } catch (IOException exception) {
            System.out.println("Error al contar lineas en archivo CSV: " + exception.getMessage());
            return 0L;
        }
        return cantidad > 0 ? cantidad - 1 : 0L; // Restar encabezado
    }

    public List<Donante> importarDonantes(Long cantidadDonantesCargados, Long cantidadMaximaRegistros, String pathArchivo) {
        List<Donante> donantes = new ArrayList<>();
        DonanteFactory donanteFactory = new DonanteFactory();
        Long cantidadASaltear = cantidadDonantesCargados + 1; // Saltear encabezado + cargados

        try (Stream<String> lineas = Files.lines(Paths.get(pathArchivo)).skip(cantidadASaltear).limit(cantidadMaximaRegistros)) {
            lineas.forEach(linea -> {
                if (linea != null && !linea.isBlank()) {
                    // Remover caracteres especiales de codificacion si existieran
                    String limpia = linea.replace("﻿", "").trim();
                    String[] datos = limpia.split(",");
                    try {
                        // RESTRICCIÓN: Si no tiene mail o la columna viene vacía/blank, omitir el registro y continuar con la siguiente fila
                        if (datos.length <= EstructuraArchivoDonantesEnum.MAIL.ordinal()
                                || datos[EstructuraArchivoDonantesEnum.MAIL.ordinal()] == null
                                || datos[EstructuraArchivoDonantesEnum.MAIL.ordinal()].trim().isBlank()) {
                            return;
                        }

                        Donante donante = donanteFactory.importarPersonaCSV(datos);
                        if (donante != null) {
                            if (donante.getFechaRegistro() == null) {
                                donante.setFechaRegistro(LocalDate.now());
                            }
                            donantes.add(donante);
                        }
                    } catch (Exception e) {
                        System.out.println("Error procesando fila CSV: " + limpia + " -> " + e.getMessage());
                    }
                }
            });
        } catch (IOException exception) {
            System.out.println("Error al importar donantes desde archivo CSV: " + exception.getMessage());
        }
        return donantes;
    }
}
