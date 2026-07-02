package ar.edu.utn.frba.ddsi.Services.impl;

import ar.edu.utn.frba.ddsi.DTOs.RutaDTO;
import ar.edu.utn.frba.ddsi.Repositories.RutaRepository;
import ar.edu.utn.frba.ddsi.Services.RutaService;
import ar.edu.utn.frba.ddsi.models.entities.Ruta.Ruta;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RutaServiceImpl implements RutaService {

    private final RutaRepository rutaRepository;

    public RutaServiceImpl(RutaRepository rutaRepository){
        this.rutaRepository = rutaRepository;
    }

    public List<Ruta> traerRutas() {
        return rutaRepository.traerRutas();
    }

    @Override
    public RutaDTO traerRuta(long id) {
        return rutaRepository.traerRuta();
    }

    @Override
    public void crearRuta(Ruta ruta) {
        rutaRepository.crearRuta(ruta);
    }

    @Override
    public void modificarRuta(long id, RutaDTO ruta) {
        rutaRepository.modifcarRuta(id, ruta);
        //TODO: Llamar al EntregaService y poner las entregas en "En traslado"
    }
}
