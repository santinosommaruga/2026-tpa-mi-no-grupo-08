package ar.edu.utn.frba.ddsi.Services;

import ar.edu.utn.frba.ddsi.models.entities.Entrega.Entrega;

public interface TrazabilidadDonacionService {
    void listaParaEntregar(Entrega entrega);
    void enCamino(Entrega entrega);
    void entregada(Entrega entrega);
    void entregaFallida(Entrega entrega, String motivo);
    void enDeposito(Entrega entrega);
}
