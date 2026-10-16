package ar.edu.utn.frba.ddsi.frontendserver.config;

import ar.edu.utn.frba.ddsi.frontendserver.services.FotoStorageService;
import jakarta.servlet.MultipartConfigElement;
import org.springframework.boot.servlet.MultipartConfigFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.unit.DataSize;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// Sirve las fotos de evidencia de las entregas en /fotos/** y permite subir imágenes de hasta 5 MB
@Configuration
public class FotosConfig implements WebMvcConfigurer {
    private final FotoStorageService fotoStorageService;

    public FotosConfig(FotoStorageService fotoStorageService) {
        this.fotoStorageService = fotoStorageService;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler(FotoStorageService.URL_BASE + "**")
                .addResourceLocations(fotoStorageService.getCarpeta().toUri().toString());
    }

    // Spring Boot limita cada archivo a 1 MB por defecto
    @Bean
    public MultipartConfigElement multipartConfigElement() {
        MultipartConfigFactory factory = new MultipartConfigFactory();
        factory.setMaxFileSize(DataSize.ofMegabytes(5));
        factory.setMaxRequestSize(DataSize.ofMegabytes(30));
        return factory.createMultipartConfig();
    }
}
