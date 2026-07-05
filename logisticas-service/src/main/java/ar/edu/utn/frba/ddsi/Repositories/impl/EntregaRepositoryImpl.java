package ar.edu.utn.frba.ddsi.Repositories.impl;

import ar.edu.utn.frba.ddsi.DTOs.EntregaDTO;
import ar.edu.utn.frba.ddsi.Repositories.EntregaRepository;
import ar.edu.utn.frba.ddsi.models.entities.Entrega.Entrega;

import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public class EntregaRepositoryImpl implements EntregaRepository {

    //TODO: hacer implementacion memoria

    @Override
    public Entrega findById(Long id) {
        return null;
    }

    @Override
    public void save(Entrega entrega) {

    }

    @Override
    public void iniciarTraslado(long id, EntregaDTO entregaDTO) {
        Entrega entrega = this.findById(entregaDTO.id());

        entrega.iniciarTraslado();
    }

    @Override
    public void completarEntrega(long id, EntregaDTO entregaDTO) {
        String fotos = "hola";
        Entrega entrega = this.findById(entregaDTO.id());

        entrega.marcarEntregada(fotos);
    }

    @Override
    public void noRecibida(long id, EntregaDTO entregaDTO) {
        Entrega entrega = this.findById(entregaDTO.id());

        entrega.marcarNoRecibida();
    }

    @Override
    public void vueltaDeposito(long id, EntregaDTO entregaDTO) {
        Entrega entrega = this.findById(entregaDTO.id());

        entrega.regresarADeposito();
    }

    @Override
    public List<Entrega> obtenerEntregas() {
        return List.of();
    }

    @Override
    public Entrega obtenerEntrega(Long id) {
        return findById(id);
    }
}
