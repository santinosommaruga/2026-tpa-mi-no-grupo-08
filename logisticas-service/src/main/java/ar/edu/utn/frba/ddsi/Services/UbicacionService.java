package ar.edu.utn.frba.ddsi.Services;

import ar.edu.utn.frba.ddsi.dto.UbicacionCamionMessage;

public interface UbicacionService {

    void ProcesarNuevaUbicacion(UbicacionCamionMessage message);

}
