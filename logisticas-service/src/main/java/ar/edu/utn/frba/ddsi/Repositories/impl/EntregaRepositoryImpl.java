package ar.edu.utn.frba.ddsi.Repositories.impl;

import ar.edu.utn.frba.ddsi.DTOs.EntregaDTO;
import ar.edu.utn.frba.ddsi.Exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.Repositories.EntregaRepository;
import ar.edu.utn.frba.ddsi.models.entities.Entrega.Entrega;
import ar.edu.utn.frba.ddsi.utils.GeneradorIDSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
@Repository
import org.springframework.stereotype.Repository;

@Repository
public class EntregaRepositoryImpl implements EntregaRepository {
    private final GeneradorIDSecuencial generadorId = new GeneradorIDSecuencial();
    List<Entrega> entregas = new ArrayList<>();
    //TODO: hacer implementacion memoria


    @Override
    public Entrega findById(Long id) {
        return entregas.stream().filter(entidad -> entidad.getId().equals(id)).findFirst().orElseThrow(() -> new ResourceNotFoundException("No se encontró el ID " + id + " en el repositorio"));
    }

    @Override
    public Entrega findByCodigo(String codigo) {
        return this.findAll().stream()
                .filter(entrega -> codigo.equalsIgnoreCase(entrega.getCodigo()))
                .findFirst()
                .orElse(null);
    }
    @Override
    public List<Entrega> findAll() {
        return new ArrayList<>(entregas);
    }
    @Override
    public void save(Entrega entrega) {
        if(entrega.getId() == null) {
            entrega.setId(generadorId.siguiente());
            entregas.add(entrega);
        }
        delete(entrega.getId());
        entregas.add(entrega);
    }
    @Override
    public void delete(Long id) {
        Entrega entrega = findById(id);
        entregas.remove(entrega);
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
