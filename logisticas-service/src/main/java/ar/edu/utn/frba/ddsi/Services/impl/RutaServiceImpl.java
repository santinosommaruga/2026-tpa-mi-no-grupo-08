package ar.edu.utn.frba.ddsi.Services.impl;

import ar.edu.utn.frba.ddsi.DTOs.RutaDTO;
import ar.edu.utn.frba.ddsi.DTOs.planificacionRutas.response.PlanificacionRutaResponse;
import ar.edu.utn.frba.ddsi.DTOs.planificacionRutas.response.RutaCalculadaResponse;
import ar.edu.utn.frba.ddsi.Exceptions.CamionInexistenteException;
import ar.edu.utn.frba.ddsi.Exceptions.ErrorAPIException;
import ar.edu.utn.frba.ddsi.Exceptions.ParadaInexistenteException;
import ar.edu.utn.frba.ddsi.Exceptions.RutaInexistenteException;
import ar.edu.utn.frba.ddsi.Repositories.CamionRepository;
import ar.edu.utn.frba.ddsi.Repositories.EntregaRepository;
import ar.edu.utn.frba.ddsi.Repositories.RutaRepository;
import ar.edu.utn.frba.ddsi.Services.PlanificacionExternaService;
import ar.edu.utn.frba.ddsi.Services.RutaService;
import ar.edu.utn.frba.ddsi.models.entities.Camion;
import ar.edu.utn.frba.ddsi.models.entities.Entrega.Entrega;
import ar.edu.utn.frba.ddsi.models.entities.Entrega.EstadoEntrega;
import ar.edu.utn.frba.ddsi.models.entities.Ruta.Ruta;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
public class RutaServiceImpl implements RutaService {

    private final CamionRepository camionRepository;
    private final EntregaRepository entregaRepository;
    private final RutaRepository rutaRepository;
    private final PlanificacionExternaService planificacionExternaService;
    @Value("${planificacion_max_lote}")
    private int PLANIFICACION_CANT_MAX;
    @Autowired
    public RutaServiceImpl(PlanificacionExternaService planificacionExternaService, RutaRepository rutaRepository, CamionRepository camionRepository, EntregaRepository entregaRepository) {
        this.planificacionExternaService = planificacionExternaService;
        this.rutaRepository = rutaRepository;
        this.camionRepository = camionRepository;
        this.entregaRepository = entregaRepository;
    }

    public List<Ruta> traerRutas() {
        return rutaRepository.traerRutas();
    }

    @Override
    public RutaDTO traerRuta(String id) {
        return rutaRepository.traerRuta(id);
    }

    @Override
    public void crearRuta(Ruta ruta) {
        rutaRepository.crearRuta(ruta);
    }

    @Override
    public void modificarRuta(String id, RutaDTO ruta) {
        rutaRepository.modifcarRuta(id, ruta);
        //TODO: Llamar al EntregaService y poner las entregas en "En traslado"; CREO QUE ESTA FUNC VUELA CON LA DE ABAJO
    }

    @Override
    public void iniciarRuta(String id, RutaDTO rutaDTO) {
        Ruta ruta = rutaRepository.findById(id);
        if(ruta == null) throw new RutaInexistenteException("la ruta con este id no existe");
        ponerEnTrasladoEntregas(ruta);
    }
    @Override
    public void planificar(PlanificacionRutaResponse response) {
        this.validarResponse(response);
        this.gestionarRutasYParadas(response);
        this.gestionarEntregasNoAsignadas(response);
    }

    private void validarResponse(PlanificacionRutaResponse response) {
        if(response == null) throw new ErrorAPIException("La respuesta de la API de Planificacion vino siendo null");
        if(response.data() == null) throw new ErrorAPIException("La data de la respuesta de la API de Planificacion vino siendo null");
        if(response.data().rutas() == null) throw new ErrorAPIException("Las rutas de la respuesta de la API de Planificacion vino siendo null");
        if(response.data().rutas().isEmpty()) throw new ErrorAPIException("Las rutas de la respuesta de la API de Planificacion vino sin rutas");
    }
    private void validarCamion(Camion camion, String patente) {
        if(camion == null) throw new CamionInexistenteException("El camión con patente " + patente + " es nulo");
    }
    private void validarEntrega(Entrega entrega, String parada) {
        if(entrega == null) throw new ParadaInexistenteException("La entrega con parada en " + parada + " es nula");
    }
    private void gestionarRutasYParadas(PlanificacionRutaResponse response) {
        response.data().rutas().forEach(ruta -> {
            Camion camion = camionRepository.findByPatente(ruta.idCamion());
            this.validarCamion(camion, ruta.idCamion());
            Ruta nuevaRuta = this.generarRuta(ruta);
            ruta.paradas().forEach(parada -> {
                Entrega entrega = entregaRepository.findByCodigo(parada.codigoEntrega());
                this.validarEntrega(entrega, parada.codigoEntrega());
                entrega.setRuta(nuevaRuta);
                entrega.setCamion(camion);
                entrega.setEstadoEntrega(EstadoEntrega.EN_TRASLADO);
                entregaRepository.save(entrega);
            });
        });
    }
    private void gestionarEntregasNoAsignadas(PlanificacionRutaResponse response) {
        List<String> codigosNoAsignados = response.data().entregasNoAsignadas();
        if (codigosNoAsignados == null || codigosNoAsignados.isEmpty()) return;
        List<String> idsNoAsignados = new ArrayList<>();
        codigosNoAsignados.forEach(codigo -> {
            Entrega entrega = entregaRepository.findByCodigo(codigo);
            this.validarEntrega(entrega, codigo);
            idsNoAsignados.add(entrega.getId());
        });
        this.planificarPorLotes(idsNoAsignados);
    }

    private Ruta generarRuta(RutaCalculadaResponse ruta) {
        Ruta nuevaRuta = new Ruta();
        // TODO checkear con los profes
        nuevaRuta.setOrigen("Av. Corrientes 1234, CABA");
        // aca tendria que ir esto creo, no estoy seguro
        nuevaRuta.setDestino(ruta.idRutaAsignada());
        nuevaRuta.setIndicaciones(
                "Distancia a recorrer: " + ruta.distanciaTotalKm() + " km. " +
                "Duración del recorrido: " + ruta.duracionTotalMins() + " minutos");
        nuevaRuta = rutaRepository.save(nuevaRuta);
        return nuevaRuta;
    }

    @Override
    public void planificarPorLotes(List<String> idsEntregasTotales) {
        for (int index = 0; index < idsEntregasTotales.size(); index += PLANIFICACION_CANT_MAX) {
            // por si esto no se entiende, genero una lista que va desde el index hasta el minimo entre la cantidad maxima y lo que quede del tamaño
            List<String> loteIds = idsEntregasTotales.subList(index, Math.min(index + PLANIFICACION_CANT_MAX, idsEntregasTotales.size()));
            planificacionExternaService.planificarEntregas(loteIds);
        }
    }

    private void ponerEnTrasladoEntregas(Ruta ruta) {
        //TODO
    }
}
