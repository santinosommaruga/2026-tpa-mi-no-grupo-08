package ar.edu.utn.frba.ddsi.Services.impl;

import ar.edu.utn.frba.ddsi.DTOs.RutaDTO;
import ar.edu.utn.frba.ddsi.Exceptions.RutaInexistenteException;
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
        return rutaRepository.traerRuta(id);
    }

    @Override
    public void crearRuta(Ruta ruta) {
        rutaRepository.crearRuta(ruta);
    }

    @Override
    public void modificarRuta(long id, RutaDTO ruta) {
        rutaRepository.modifcarRuta(id, ruta);
        //TODO: Llamar al EntregaService y poner las entregas en "En traslado"; CREO QUE ESTA FUNC VUELA CON LA DE ABAJO
    }

    @Override
    public void iniciarRuta(long id, RutaDTO rutaDTO) {
        Ruta ruta = rutaRepository.findById(id);

        if(ruta == null) throw new RutaInexistenteException("la ruta con este id no existe");

        ponerEnTrasladoEntregas(ruta);
    }

    private void ponerEnTrasladoEntregas(Ruta ruta) {
        //TODO
    }
}
