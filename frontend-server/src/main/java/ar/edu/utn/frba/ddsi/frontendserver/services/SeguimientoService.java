package ar.edu.utn.frba.ddsi.frontendserver.services;

import ar.edu.utn.frba.ddsi.frontendserver.clients.LogisticaClient;
import ar.edu.utn.frba.ddsi.frontendserver.dto.logistica.EntregaDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.logistica.RutaDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.logistica.SeguimientoDTO;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Entregas en traslado con la ruta (y la última posición) del camión que las lleva.
 * Lo usan las pantallas de seguimiento del donante y de la entidad beneficiaria.
 */
@Service
public class SeguimientoService {
    private final LogisticaClient logisticaClient;

    public SeguimientoService(LogisticaClient logisticaClient) {
        this.logisticaClient = logisticaClient;
    }

    public List<SeguimientoDTO> entregasEnCaminoDelDonante(Long idDonante) {
        return entregasEnCamino(e -> Objects.equals(e.idDonante(), idDonante));
    }

    public List<SeguimientoDTO> entregasEnCaminoDeLaEntidad(Long idEntidad) {
        return entregasEnCamino(e -> Objects.equals(e.idEntidadBeneficiaria(), idEntidad));
    }

    private List<SeguimientoDTO> entregasEnCamino(Predicate<EntregaDTO> esDelUsuario) {
        List<EntregaDTO> entregas = logisticaClient.listarEntregas().stream()
                .filter(esDelUsuario)
                .filter(EntregaDTO::enTraslado)
                .filter(e -> e.rutaId() != null)
                .toList();
        if (entregas.isEmpty()) return List.of();

        Map<String, RutaDTO> rutasPorId = logisticaClient.listarRutas().stream()
                .collect(Collectors.toMap(RutaDTO::id, Function.identity(), (a, b) -> a));
        return entregas.stream()
                .filter(e -> rutasPorId.containsKey(e.rutaId()))
                .map(e -> new SeguimientoDTO(e, rutasPorId.get(e.rutaId())))
                .toList();
    }
}
