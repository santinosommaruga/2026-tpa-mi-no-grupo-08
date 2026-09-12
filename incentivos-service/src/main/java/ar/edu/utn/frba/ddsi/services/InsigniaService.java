package ar.edu.utn.frba.ddsi.services;

import ar.edu.utn.frba.ddsi.models.entities.Insignia.Insignia;

import java.util.List;

public interface InsigniaService {
    List<Insignia> buscarInsigniasObtenidas(Long id);
    void publicarInsignia(Insignia insignia);
}
