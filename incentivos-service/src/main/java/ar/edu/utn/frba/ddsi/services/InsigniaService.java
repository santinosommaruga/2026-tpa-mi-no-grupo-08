package ar.edu.utn.frba.ddsi.services;

import ar.edu.utn.frba.ddsi.models.entities.Insignia.Insignia;

import java.util.List;

public interface InsigniaService {
    List<Insignia> buscarInsigniasObtenidas(Long id);
    List<Insignia> buscarInsigniasVisibles(Long id);
    void publicarInsignia(String nombreUsuario, Insignia insignia);
}
