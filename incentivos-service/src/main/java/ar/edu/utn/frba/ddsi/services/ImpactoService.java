package ar.edu.utn.frba.ddsi.services;

import ar.edu.utn.frba.ddsi.dtos.DonacionEntregadaEvent;
import ar.edu.utn.frba.ddsi.dtos.ImpactoDonanteDTO;

public interface ImpactoService {
    void registrarEntrega(DonacionEntregadaEvent evento);
    ImpactoDonanteDTO impacto(Long idDonante);
}
