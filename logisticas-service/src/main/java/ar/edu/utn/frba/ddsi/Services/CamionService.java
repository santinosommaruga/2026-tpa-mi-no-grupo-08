package ar.edu.utn.frba.ddsi.Services;

import ar.edu.utn.frba.ddsi.DTOs.CamionDTO;
import ar.edu.utn.frba.ddsi.models.entities.Camion;

import java.util.List;

public interface CamionService {
    List<Camion> obtenerCamiones();
    Camion obtenerCamion(String id);
    Camion crearCamion(CamionDTO camion);
    Camion modificarCamion(String id, CamionDTO camion);
    void eliminarCamion(String id);
}
