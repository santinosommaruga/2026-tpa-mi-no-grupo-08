package ar.edu.utn.frba.ddsi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@EnableAsync
@EnableFeignClients
@EnableScheduling
@ConfigurationPropertiesScan
public class LogisticasServiceApplication {
  public static void main(String[] args) {
    SpringApplication.run(LogisticasServiceApplication.class, args);
  }
}


