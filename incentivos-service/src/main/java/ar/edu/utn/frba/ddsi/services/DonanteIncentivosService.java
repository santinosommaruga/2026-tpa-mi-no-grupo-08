package ar.edu.utn.frba.ddsi.services;

import ar.edu.utn.frba.ddsi.dtos.AltaDonanteRequest;
import ar.edu.utn.frba.ddsi.dtos.MetricasDonanteDTO;
import ar.edu.utn.frba.ddsi.dtos.MisionActualDTO;

public interface DonanteIncentivosService {
    void registrar(AltaDonanteRequest request);
    MetricasDonanteDTO metricas(Long idDonante);
    MisionActualDTO misionActual(Long idDonante);
    void cambiarVisibilidadInsignias(Long idDonante, boolean visibles);
}
