package ar.edu.utn.frba.ddsi.donaciones.utils;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.contacto.TipoContactoEnum;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.DonanteBuilder;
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
    public int obtenerCantidadDonantes(String pathArchivo) {
        int cantidad = 0;
        try (Stream<String> lineas = Files.lines(Paths.get(pathArchivo))) {
            cantidad = (int) lineas.count();
        } catch (IOException exception) {
            System.out.println(exception.getMessage());
        }
        return cantidad - 1; // por el encabezado
    }
    public List<Donante> importarDonantes(int cantidadDonantesCargados, int cantidadMaximaRegistros, String pathArchivo) {
        List<Donante> donantes = new ArrayList<Donante>();
        DonanteBuilder donanteBuilder = new DonanteBuilder();
        int cantidadASaltear = (cantidadDonantesCargados == 0)? 1 : cantidadDonantesCargados;
        try (Stream<String> lineas = Files.lines(Paths.get(pathArchivo)).skip(cantidadASaltear).limit(cantidadMaximaRegistros)) {
            lineas.forEach(linea -> {
                String[] datos = linea.split(",");
                Donante donante =
                        donanteBuilder.conNombre(datos[EstructuraArchivoDonantesEnum.NOMBRE_RAZON_SOCIAL.ordinal()])
                                .conIdentificador(datos[EstructuraArchivoDonantesEnum.DOCUMENTO.ordinal()])
                                .conContactos(TipoContactoEnum.MAIL, datos[EstructuraArchivoDonantesEnum.MAIL.ordinal()])
                                .conContactos(TipoContactoEnum.TELEFONO, datos[EstructuraArchivoDonantesEnum.TELEFONO.ordinal()])
                                .build();
                donantes.add(donante);
            });
        } catch (IOException exception) {
            System.out.println(exception.getMessage());
        }
        return donantes;
    }
}
