package ar.edu.utn.frba.ddsi.Services.impl;

import ar.edu.utn.frba.ddsi.DTOs.CamionDTO;
import ar.edu.utn.frba.ddsi.Exceptions.EstadoInvalidoException;
import ar.edu.utn.frba.ddsi.Exceptions.RecursoDuplicadoException;
import ar.edu.utn.frba.ddsi.Repositories.CamionRepository;
import ar.edu.utn.frba.ddsi.Repositories.RutaRepository;
import ar.edu.utn.frba.ddsi.Services.CamionService;
import ar.edu.utn.frba.ddsi.models.entities.Camion;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CamionServiceImpl implements CamionService {

    private final CamionRepository camionRepository;
    private final RutaRepository rutaRepository;

    public CamionServiceImpl(CamionRepository camionRepository, RutaRepository rutaRepository) {
        this.camionRepository = camionRepository;
        this.rutaRepository = rutaRepository;
    }

    @Override
    public List<Camion> obtenerCamiones() {
        return camionRepository.findAll();
    }

    @Override
    public Camion obtenerCamion(String id) {
        return camionRepository.findById(id);
    }

    @Override
    public Camion crearCamion(CamionDTO dto) {
        validar(dto);
        String patente = normalizar(dto.patente());
        if (camionRepository.findByPatente(patente) != null) {
            throw new RecursoDuplicadoException("Ya existe un camión con patente " + patente);
        }
        validarChoferLibre(dto.idChofer(), null);
        return camionRepository.save(new Camion(null, patente, dto.capacidadVolumen(), dto.altura(), dto.capacidadCarga(), dto.idChofer()));
    }

    @Override
    public Camion modificarCamion(String id, CamionDTO dto) {
        validar(dto);
        Camion camion = camionRepository.findById(id);
        String patente = normalizar(dto.patente());
        Camion conEsaPatente = camionRepository.findByPatente(patente);
        if (conEsaPatente != null && !conEsaPatente.getId().equals(id)) {
            throw new RecursoDuplicadoException("Ya existe un camión con patente " + patente);
        }
        if (!camion.getPatente().equalsIgnoreCase(patente) && rutaRepository.tieneRutaActiva(camion.getPatente())) {
            throw new EstadoInvalidoException("No se puede cambiar la patente de un camión con una ruta planificada o en curso");
        }
        validarChoferLibre(dto.idChofer(), id);
        camion.setPatente(patente);
        camion.setCapacidadVolumen(dto.capacidadVolumen());
        camion.setAltura(dto.altura());
        camion.setCapacidadCarga(dto.capacidadCarga());
        camion.setIdChofer(dto.idChofer());
        return camionRepository.save(camion);
    }

    @Override
    public void eliminarCamion(String id) {
        Camion camion = camionRepository.findById(id);
        if (rutaRepository.tieneRutaActiva(camion.getPatente())) {
            throw new EstadoInvalidoException("No se puede eliminar un camión con una ruta planificada o en curso");
        }
        camionRepository.delete(id);
    }

    private void validar(CamionDTO dto) {
        if (dto == null || dto.patente() == null || dto.patente().isBlank()) {
            throw new IllegalArgumentException("La patente es obligatoria");
        }
        if (noPositivo(dto.capacidadCarga()) || noPositivo(dto.capacidadVolumen()) || noPositivo(dto.altura())) {
            throw new IllegalArgumentException("Capacidad de carga (kg), volumen (m3) y altura (m) deben ser mayores a 0");
        }
    }

    private void validarChoferLibre(Long idChofer, String idCamion) {
        if (idChofer == null) {
            return;
        }
        Camion conEseChofer = camionRepository.findByIdChofer(idChofer);
        if (conEseChofer != null && !conEseChofer.getId().equals(idCamion)) {
            throw new RecursoDuplicadoException("El chofer " + idChofer + " ya tiene asignado el camión " + conEseChofer.getPatente());
        }
    }

    private boolean noPositivo(Double valor) {
        return valor == null || valor <= 0;
    }

    private String normalizar(String patente) {
        return patente.trim().toUpperCase();
    }
}
