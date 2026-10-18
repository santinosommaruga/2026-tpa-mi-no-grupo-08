package ar.edu.utn.frba.ddsi.frontendserver.services;

import ar.edu.utn.frba.ddsi.frontendserver.clients.LogisticaClient;
import ar.edu.utn.frba.ddsi.frontendserver.dto.logistica.EntregaDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.logistica.ResumenEntregasDTO;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

// Resumen de entregas para los dashboards del donante y de la entidad
@Service
public class ResumenEntregasService {
    private final LogisticaClient logisticaClient;

    public ResumenEntregasService(LogisticaClient logisticaClient) {
        this.logisticaClient = logisticaClient;
    }

    public ResumenEntregasDTO delDonante(Long idDonante) {
        return resumen(e -> Objects.equals(e.idDonante(), idDonante));
    }

    public ResumenEntregasDTO deLaEntidad(Long idEntidad) {
        return resumen(e -> Objects.equals(e.idEntidadBeneficiaria(), idEntidad));
    }

    private ResumenEntregasDTO resumen(Predicate<EntregaDTO> esDelUsuario) {
        List<EntregaDTO> entregas = logisticaClient.listarEntregas().stream().filter(esDelUsuario).toList();
        return new ResumenEntregasDTO(
                contar(entregas, "PENDIENTE"),
                contar(entregas, "EN_TRASLADO"),
                contar(entregas, "ENTREGADA"),
                contar(entregas, "NO_RECIBIDA"),
                entregas.stream().filter(EntregaDTO::enTraslado).findFirst().orElse(null));
    }

    private long contar(List<EntregaDTO> entregas, String estado) {
        return entregas.stream().filter(e -> estado.equals(e.estado())).count();
    }
}
