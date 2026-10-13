package ar.edu.utn.frba.ddsi.Repositories.mongo;

import ar.edu.utn.frba.ddsi.DTOs.RutaDTO;
import ar.edu.utn.frba.ddsi.Exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.Repositories.RutaRepository;
import ar.edu.utn.frba.ddsi.Repositories.spring.RutaRepositorySpringData;
import ar.edu.utn.frba.ddsi.models.entities.Ruta.Ruta;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@AllArgsConstructor
public class RutaRepositoryImplMongo implements RutaRepository {

    private final RutaRepositorySpringData springDataRepository;

    @Override
    public List<Ruta> traerRutas() {
        return springDataRepository.findAll();
    }

    @Override
    public RutaDTO traerRuta(String id) {
        Ruta ruta = findById(id);
        return new RutaDTO(ruta.getOrigen(), ruta.getDestino(), ruta.getIndicaciones());
    }

    @Override
    public void crearRuta(Ruta ruta) {
        save(ruta);
    }

    @Override
    public void modifcarRuta(String id, RutaDTO rutaDTO) {
        Ruta ruta = findById(id);
        ruta.setOrigen(rutaDTO.origen());
        ruta.setDestino(rutaDTO.destino());
        ruta.setIndicaciones(rutaDTO.indicaciones());
        save(ruta);
    }

    @Override
    public void iniciarRuta(String id, RutaDTO rutaDTO) {
        // Sin uso: RutaServiceImpl.iniciarRuta resuelve la lógica con findById
    }

    @Override
    public Ruta findById(String id) {
        return springDataRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el ID " + id + " en el repositorio"));
    }

    @Override
    public Ruta save(Ruta ruta) {
        return springDataRepository.save(ruta);
    }

    @Override
    public void delete(String id) {
        springDataRepository.deleteById(id);
    }
}
