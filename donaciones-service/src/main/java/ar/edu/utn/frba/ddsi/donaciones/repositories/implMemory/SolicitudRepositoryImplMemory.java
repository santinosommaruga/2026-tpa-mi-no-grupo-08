package ar.edu.utn.frba.ddsi.donaciones.repositories.implMemory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.SolicitudNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.repositories.SolicitudRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIDSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class SolicitudRepositoryImplMemory implements SolicitudRepository {
    private final GeneradorIDSecuencial generadorId = new GeneradorIDSecuencial();
    List<SolicitudNecesidad> solicitudes = new ArrayList<>();
    @Override
    public List<SolicitudNecesidad> findAll() {
        return new ArrayList<>(solicitudes);
    }

    @Override
    public Optional<SolicitudNecesidad> findByID(Long id) {
        return solicitudes.stream().filter(solicitud -> solicitud.getId().equals(id)).findFirst();
    }

    @Override
    public SolicitudNecesidad save(SolicitudNecesidad solicitud) {
        if(solicitud.getId() == null) {
            solicitud.setId(generadorId.siguiente());
            solicitudes.add(solicitud);
            return solicitud;
        }
        delete(solicitud);
        solicitudes.add(solicitud);
        return solicitud;
    }

    @Override
    public void delete(SolicitudNecesidad solicitud) {
        if(solicitud.getId() == null) return;
        solicitudes.removeIf(solicitudAlmacenada -> solicitudAlmacenada.getId().equals(solicitud.getId()));
    }
}
