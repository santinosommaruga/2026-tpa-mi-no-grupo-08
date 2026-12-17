package ar.edu.utn.frba.ddsi.frontendserver.services;

import ar.edu.utn.frba.ddsi.frontendserver.clients.LogisticaClient;
import ar.edu.utn.frba.ddsi.frontendserver.clients.UbicacionCamionPublisher;
import ar.edu.utn.frba.ddsi.frontendserver.dto.logistica.HojaDeRutaDTO;
import ar.edu.utn.frba.ddsi.frontendserver.exceptions.ApiException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class HojaDeRutaService {
    private final LogisticaClient logisticaClient;
    private final UbicacionCamionPublisher ubicacionPublisher;

    public HojaDeRutaService(LogisticaClient logisticaClient, UbicacionCamionPublisher ubicacionPublisher) {
        this.logisticaClient = logisticaClient;
        this.ubicacionPublisher = ubicacionPublisher;
    }

    public Optional<HojaDeRutaDTO> delChofer(Long idChofer) {
        try {
            return Optional.of(logisticaClient.hojaDeRuta(idChofer));
        } catch (ApiException e) {
            if (e.getStatus() == 404) {
                return Optional.empty();
            }
            throw e;
        }
    }

    public HojaDeRutaDTO iniciarRecorrido(Long idChofer) {
        HojaDeRutaDTO hoja = delChofer(idChofer)
                .orElseThrow(() -> new ApiException(404, "No tenés una ruta asignada para iniciar"));
        if (!hoja.planificada()) {
            throw new ApiException(409, "Este recorrido ya fue iniciado");
        }
        logisticaClient.iniciarRuta(hoja.idRuta());
        return hoja;
    }

    public void informarUbicacion(Long idChofer, double latitud, double longitud) {
        if (!Double.isFinite(latitud) || !Double.isFinite(longitud)
                || latitud < -90 || latitud > 90 || longitud < -180 || longitud > 180) {
            throw new ApiException(400, "La ubicación no es válida");
        }
        HojaDeRutaDTO hoja = delChofer(idChofer)
                .filter(HojaDeRutaDTO::enCurso)
                .orElseThrow(() -> new ApiException(409, "No tenés un recorrido en curso"));
        ubicacionPublisher.publicar(hoja.patenteCamion(), latitud, longitud);
    }

    public void registrarEntregaFallida(Long idChofer, String idEntrega, String motivo) {
        if (motivo == null || motivo.isBlank()) {
            throw new ApiException(400, "Contanos por qué no se pudo entregar");
        }
        logisticaClient.registrarEntregaFallida(idChofer, idEntrega, motivo.trim());
    }
}