package ar.edu.utn.frba.ddsi.services;

import ar.edu.utn.frba.ddsi.dtos.InsigniaDTO;
import ar.edu.utn.frba.ddsi.models.entities.Insignia.Insignia;
import ar.edu.utn.frba.ddsi.repositories.InsigniaRepository;

import java.util.List;

public interface InsigniaService {
    List<Insignia> buscarInsigniasObtenidas(Long id);
    void publicarInsignia(Insignia insignia);
}
