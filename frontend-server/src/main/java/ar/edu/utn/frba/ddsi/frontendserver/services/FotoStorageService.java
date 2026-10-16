package ar.edu.utn.frba.ddsi.frontendserver.services;

import ar.edu.utn.frba.ddsi.frontendserver.exceptions.ValidationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Guarda las fotos de evidencia de las entregas en una carpeta local (donatrack.fotos.dir)
 * y devuelve la URL pública con la que se sirven (/fotos/...). Logística guarda solo esas URLs.
 */
@Service
public class FotoStorageService {
    public static final String URL_BASE = "/fotos/";
    public static final long TAMANIO_MAXIMO = 5L * 1024 * 1024; // 5 MB por imagen
    private static final Map<String, String> EXTENSIONES = Map.of("image/jpeg", ".jpg", "image/png", ".png");

    private final Path carpeta;

    public FotoStorageService(@Value("${donatrack.fotos.dir:fotos-entregas}") String carpeta) {
        this.carpeta = Path.of(carpeta).toAbsolutePath().normalize();
    }

    public Path getCarpeta() {
        return carpeta;
    }

    // Devuelve las URLs de las fotos guardadas, en el mismo orden; ignora los inputs vacíos
    public List<String> guardar(List<MultipartFile> fotos) {
        List<MultipartFile> archivos = fotos == null ? List.of() : fotos.stream().filter(f -> f != null && !f.isEmpty()).toList();
        validar(archivos);
        List<String> urls = new ArrayList<>();
        try {
            Files.createDirectories(carpeta);
            for (MultipartFile archivo : archivos) {
                // Nombre aleatorio: no se puede pisar ni adivinar el archivo de otra entrega
                String nombre = UUID.randomUUID() + EXTENSIONES.get(archivo.getContentType());
                try (InputStream in = archivo.getInputStream()) {
                    Files.copy(in, carpeta.resolve(nombre), StandardCopyOption.REPLACE_EXISTING);
                }
                urls.add(URL_BASE + nombre);
            }
        } catch (IOException e) {
            throw new IllegalStateException("No se pudieron guardar las fotos", e);
        }
        return urls;
    }

    private void validar(List<MultipartFile> archivos) {
        ValidationException errores = new ValidationException("Errores en las fotos");
        for (MultipartFile archivo : archivos) {
            if (!EXTENSIONES.containsKey(archivo.getContentType())) {
                errores.addFieldError("fotos", "\"" + archivo.getOriginalFilename() + "\" no es una imagen JPG o PNG");
            } else if (archivo.getSize() > TAMANIO_MAXIMO) {
                errores.addFieldError("fotos", "\"" + archivo.getOriginalFilename() + "\" supera los 5 MB");
            }
        }
        if (errores.hasFieldErrors()) throw errores;
    }
}
