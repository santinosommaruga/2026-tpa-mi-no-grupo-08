package ar.edu.utn.frba.ddsi.frontendserver.services;

import ar.edu.utn.frba.ddsi.frontendserver.clients.LogisticaClient;
import ar.edu.utn.frba.ddsi.frontendserver.dto.logistica.CamionDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.logistica.EntregaDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.logistica.HojaDeRutaDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.logistica.RutaDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.logistica.SeguimientoDTO;
import ar.edu.utn.frba.ddsi.frontendserver.exceptions.ApiException;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

// Entregas en traslado con la ruta del camión, para el seguimiento del donante y de la entidad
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
        Set<String> patentes = entregas.stream()
                .map(e -> rutasPorId.get(e.rutaId()))
                .filter(Objects::nonNull)
                .map(RutaDTO::patenteCamion)
                .collect(Collectors.toSet());
        Map<String, HojaDeRutaDTO> hojas = hojasDeRuta(patentes);
        Map<String, List<EntregaDTO>> entregasPorRuta = entregas.stream()
                .filter(e -> rutasPorId.containsKey(e.rutaId()))
                .collect(Collectors.groupingBy(EntregaDTO::rutaId, java.util.LinkedHashMap::new, Collectors.toList()));
        return entregasPorRuta.entrySet().stream()
                .map(grupo -> {
                    HojaDeRutaDTO hoja = hojas.get(grupo.getKey());
                    List<HojaDeRutaDTO.ParadaDTO> paradas = hoja == null || hoja.paradas() == null ? List.of() : hoja.paradas();
                    SeguimientoDTO seguimiento = new SeguimientoDTO(grupo.getValue(), rutasPorId.get(grupo.getKey()),
                            paradas, hoja == null ? null : hoja.posicionDeposito());
                    List<EntregaDTO> ordenadas = grupo.getValue().stream()
                            .sorted(java.util.Comparator.comparing(e -> {
                                HojaDeRutaDTO.ParadaDTO parada = seguimiento.paradaDe(e);
                                return parada == null || parada.numero() == null ? Integer.MAX_VALUE : parada.numero();
                            }))
                            .toList();
                    return new SeguimientoDTO(ordenadas, seguimiento.ruta(), paradas, seguimiento.deposito());
                })
                .toList();
    }

    private Map<String, HojaDeRutaDTO> hojasDeRuta(Set<String> patentes) {
        Map<String, HojaDeRutaDTO> hojas = new HashMap<>();
        for (CamionDTO camion : logisticaClient.listarCamiones()) {
            if (camion.idChofer() == null || !patentes.contains(camion.patente())) continue;
            try {
                HojaDeRutaDTO hoja = logisticaClient.hojaDeRuta(camion.idChofer());
                if (hoja != null) hojas.put(hoja.idRuta(), hoja);
            } catch (ApiException e) {
                if (e.getStatus() != 404) throw e;
            }
        }
        return hojas;
    }
}
