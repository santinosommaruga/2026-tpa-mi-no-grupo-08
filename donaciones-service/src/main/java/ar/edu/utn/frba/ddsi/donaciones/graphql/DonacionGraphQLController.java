package ar.edu.utn.frba.ddsi.donaciones.graphql;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.DonacionService;
import lombok.AllArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.time.LocalDate;
import java.util.List;

@Controller
@AllArgsConstructor
public class DonacionGraphQLController {

  private final DonacionService donacionService;

  @QueryMapping
  public List<DonacionResponse> donaciones(
      @Argument String fechaInicio,
      @Argument String fechaFin) {
    LocalDate inicio = fechaInicio != null ? LocalDate.parse(fechaInicio) : null;
    LocalDate fin = fechaFin != null ? LocalDate.parse(fechaFin) : null;
    return donacionService.findAll(inicio, fin).donaciones();
  }

  @QueryMapping
  public DonacionResponse donacion(@Argument Long id) {
    return donacionService.findByID(id);
  }
}