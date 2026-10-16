package ar.edu.utn.frba.ddsi.frontendserver.services;

import ar.edu.utn.frba.ddsi.frontendserver.clients.LogisticaClient;
import ar.edu.utn.frba.ddsi.frontendserver.dto.logistica.EntregaDTO;
import ar.edu.utn.frba.ddsi.frontendserver.exceptions.ApiException;
import ar.edu.utn.frba.ddsi.frontendserver.exceptions.ValidationException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Entregas que recibe una entidad beneficiaria (logisticas-service): listado, confirmación de
 * recepción con fotos y aviso de entrega no recibida. Siempre verifica que la entrega sea de esa entidad.
 */
@Service
public class RecepcionService {
    // Orden del listado: primero lo que requiere acción de la entidad
    private static final Map<String, Integer> ORDEN = Map.of("EN_TRASLADO", 0, "PENDIENTE", 1, "NO_RECIBIDA", 2, "ENTREGADA", 3);

    private final LogisticaClient logisticaClient;
    private final FotoStorageService fotoStorageService;

    public RecepcionService(LogisticaClient logisticaClient, FotoStorageService fotoStorageService) {
        this.logisticaClient = logisticaClient;
        this.fotoStorageService = fotoStorageService;
    }

    // estado: null = todas, o PENDIENTE | EN_TRASLADO | ENTREGADA | NO_RECIBIDA
    public List<EntregaDTO> entregasDeLaEntidad(Long idEntidad, String estado) {
        return logisticaClient.listarEntregas().stream()
                .filter(e -> Objects.equals(e.idEntidadBeneficiaria(), idEntidad))
                .filter(e -> estado == null || estado.equals(e.estado()))
                .sorted(Comparator.comparing((EntregaDTO e) -> ORDEN.getOrDefault(e.estado(), 9))
                        .thenComparing(EntregaDTO::codigo, Comparator.nullsLast(String::compareTo)))
                .toList();
    }

    // La entrega que se va a confirmar; ApiException 404 si no existe o no es de esta entidad
    public EntregaDTO entregaDeLaEntidad(String idEntrega, Long idEntidad) {
        EntregaDTO entrega = logisticaClient.obtenerEntrega(idEntrega);
        if (!Objects.equals(entrega.idEntidadBeneficiaria(), idEntidad)) {
            throw new ApiException(404, "La entrega " + idEntrega + " no está asignada a tu entidad");
        }
        return entrega;
    }

    public void confirmarRecepcion(String idEntrega, Long idEntidad, List<MultipartFile> fotos) {
        validarQueSePuedaRecibir(entregaDeLaEntidad(idEntrega, idEntidad));
        List<String> urls = fotoStorageService.guardar(fotos);
        logisticaClient.confirmarEntrega(idEntrega, urls);
    }

    public void informarNoRecibida(String idEntrega, Long idEntidad, String motivo) {
        if (motivo == null || motivo.isBlank()) {
            ValidationException errores = new ValidationException("Falta el motivo");
            errores.addFieldError("motivo", "Contanos por qué no se recibió la entrega (por ejemplo: «Nadie respondió al timbre»)");
            throw errores;
        }
        validarQueSePuedaRecibir(entregaDeLaEntidad(idEntrega, idEntidad));
        logisticaClient.marcarNoRecibida(idEntrega, motivo.trim());
    }

    // Logística solo acepta confirmar o rechazar una entrega que está en traslado
    private void validarQueSePuedaRecibir(EntregaDTO entrega) {
        if (!entrega.enTraslado()) {
            throw new ValidationException("Solo se puede confirmar o rechazar una entrega que está en traslado");
        }
    }
}
