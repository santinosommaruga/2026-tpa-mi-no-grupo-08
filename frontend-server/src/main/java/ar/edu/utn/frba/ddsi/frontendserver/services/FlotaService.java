package ar.edu.utn.frba.ddsi.frontendserver.services;

import ar.edu.utn.frba.ddsi.frontendserver.clients.LogisticaClient;
import ar.edu.utn.frba.ddsi.frontendserver.dto.logistica.CamionDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.logistica.CamionForm;
import ar.edu.utn.frba.ddsi.frontendserver.dto.logistica.CamionVistaDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.logistica.EntregaDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.logistica.ResumenLogisticaDTO;
import ar.edu.utn.frba.ddsi.frontendserver.dto.logistica.RutaDTO;
import ar.edu.utn.frba.ddsi.frontendserver.exceptions.ApiException;
import ar.edu.utn.frba.ddsi.frontendserver.exceptions.ValidationException;
import org.springframework.stereotype.Service;

import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Flota de camiones, rutas y entregas para el panel de administración.
 * Valida los formularios antes de llamar a logisticas-service, que además hace sus propias validaciones.
 */
@Service
public class FlotaService {
    private final LogisticaClient logisticaClient;

    public FlotaService(LogisticaClient logisticaClient) {
        this.logisticaClient = logisticaClient;
    }

    // Camiones ordenados por patente, marcando los que tienen una ruta planificada o en curso
    public List<CamionVistaDTO> obtenerFlota(List<RutaDTO> rutas) {
        Set<String> patentesOcupadas = rutas.stream()
                .filter(RutaDTO::ocupaAlCamion)
                .map(RutaDTO::patenteCamion)
                .collect(Collectors.toSet());
        return logisticaClient.listarCamiones().stream()
                .sorted(Comparator.comparing(CamionDTO::patente, Comparator.nullsLast(String::compareTo)))
                .map(c -> new CamionVistaDTO(c, patentesOcupadas.contains(c.patente())))
                .toList();
    }

    // Indicadores para el dashboard: se calculan con las listas que ya expone Logística
    public ResumenLogisticaDTO obtenerResumen() {
        List<RutaDTO> rutas = obtenerRutas();
        List<CamionVistaDTO> flota = obtenerFlota(rutas); //te trae los camiones sin entregas asignadas
        List<EntregaDTO> entregas = logisticaClient.listarEntregas();
        YearMonth mesActual = YearMonth.now();

        int ocupados = (int) flota.stream().filter(CamionVistaDTO::ocupado).count();
        List<EntregaDTO> pendientes = entregas.stream().filter(EntregaDTO::pendiente).toList();
        int realizadasEsteMes = (int) entregas.stream()
                .filter(e -> "ENTREGADA".equals(e.estado()) && e.fechaEntrega() != null)
                .filter(e -> YearMonth.from(e.fechaEntrega()).equals(mesActual))
                .count();

        return new ResumenLogisticaDTO(
                flota.size() - ocupados,
                ocupados,
                pendientes.size(),
                (int) pendientes.stream().filter(e -> e.rutaId() == null).count(),
                realizadasEsteMes);
    }

    public List<RutaDTO> obtenerRutas() {
        return logisticaClient.listarRutas();
    }

    public List<RutaDTO> rutasEnCurso(List<RutaDTO> rutas) {
        return rutas.stream().filter(RutaDTO::enCurso).toList();
    }

    public List<EntregaDTO> obtenerEntregasPendientes() {
        return logisticaClient.listarEntregas().stream().filter(EntregaDTO::pendiente).toList();
    }

    public CamionDTO crearCamion(CamionForm form) {
        validar(form);
        try {
            return logisticaClient.crearCamion(form.toDTO());
        } catch (ApiException e) {
            throw comoErrorDeCampo(e);
        }
    }

    public CamionDTO actualizarCamion(CamionForm form) {
        if (form.getId() == null || form.getId().isBlank()) {
            throw new ValidationException("No se indicó qué camión modificar");
        }
        validar(form);
        try {
            return logisticaClient.modificarCamion(form.getId(), form.toDTO());
        } catch (ApiException e) {
            throw comoErrorDeCampo(e);
        }
    }

    public void eliminarCamion(String id) {
        logisticaClient.eliminarCamion(id);
    }

    public void planificarPendientes() {
        logisticaClient.planificarPendientes();
    }

    private void validar(CamionForm form) {
        ValidationException errores = new ValidationException("Errores de validación");
        if (form.getPatente() == null || form.getPatente().isBlank()) {
            errores.addFieldError("patente", "La patente es obligatoria");
        }
        if (form.getCapacidadCarga() == null || form.getCapacidadCarga() <= 0) {
            errores.addFieldError("capacidadCarga", "La capacidad de carga debe ser mayor a 0");
        }
        if (form.getCapacidadVolumen() == null || form.getCapacidadVolumen() <= 0) {
            errores.addFieldError("capacidadVolumen", "El volumen debe ser mayor a 0");
        }
        if (form.getAltura() == null || form.getAltura() <= 0) {
            errores.addFieldError("altura", "La altura debe ser mayor a 0");
        }
        if (errores.hasFieldErrors()) {
            throw errores;
        }
    }

    // Logística rechaza la patente repetida con 409: se muestra como error del campo "patente"
    private RuntimeException comoErrorDeCampo(ApiException e) {
        if (e.esConflicto() && e.getMessage() != null && e.getMessage().toLowerCase().contains("patente")) {
            ValidationException errores = new ValidationException(e.getMessage());
            errores.addFieldError("patente", e.getMessage());
            return errores;
        }
        return e;
    }
}
