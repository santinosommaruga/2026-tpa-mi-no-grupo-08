package ar.edu.utn.frba.ddsi.observabilidad;

import feign.micrometer.DefaultFeignObservationConvention;
import feign.micrometer.MicrometerObservationCapability;
import io.micrometer.observation.ObservationRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FeignObservabilidadConfig {

    @Bean
    public MicrometerObservationCapability micrometerObservationCapability(ObservationRegistry registry) {
        return new MicrometerObservationCapability(registry, new DefaultFeignObservationConvention() {
            @Override
            public String getName() {
                return "feign.client.requests";
            }
        });
    }
}
