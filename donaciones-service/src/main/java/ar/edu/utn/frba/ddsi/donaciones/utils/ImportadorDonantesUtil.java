package ar.edu.utn.frba.ddsi.donaciones.utils;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.factory.PersonaFactory;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

@NoArgsConstructor
@Component
public class ImportadorDonantesUtil {
    public Long obtenerCantidadDonantes(String pathArchivo) {
        Long cantidad = 0L;
        try (Stream<String> lineas = Files.lines(Paths.get(pathArchivo))) {
            cantidad = lineas.count();
        } catch (IOException exception) {
            System.out.println(exception.getMessage());
        }
        return cantidad - 1; // por el encabezado
    }
    public List<Donante> importarDonantes(Long cantidadDonantesCargados, Long cantidadMaximaRegistros, String pathArchivo) {
        List<Donante> donantes = new ArrayList<Donante>();
        PersonaFactory personaFactory = new PersonaFactory();
        Long cantidadASaltear = cantidadDonantesCargados + 1; // por el encabezado
        try (Stream<String> lineas = Files.lines(Paths.get(pathArchivo)).skip(cantidadASaltear).limit(cantidadMaximaRegistros)) {
            lineas.forEach(linea -> {
                String[] datos = linea.split(",");
                Donante donante = personaFactory.importarPersonaCSV(datos);
                donantes.add(donante);
            });
        } catch (IOException exception) {
            System.out.println(exception.getMessage());
        }
        return donantes;
    }
}
