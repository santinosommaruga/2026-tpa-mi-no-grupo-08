package ar.edu.utn.frba.ddsi.services;

import ar.edu.utn.frba.ddsi.dtos.InsigniaDTO;
import ar.edu.utn.frba.ddsi.models.entities.Insignia.Insignia;
import ar.edu.utn.frba.ddsi.repositories.InsigniaRepository;

import java.util.List;

public interface InsigniaService {
    public List<Insignia> buscarInsigniasObtenidas(Long id);
    public void publicarInsignia(InsigniaDTO insignia);
    public InsigniaDTO toDTO(Insignia insignia);
}
