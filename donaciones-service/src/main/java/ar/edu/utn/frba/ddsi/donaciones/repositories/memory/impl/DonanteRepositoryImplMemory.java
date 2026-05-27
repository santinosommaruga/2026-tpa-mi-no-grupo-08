package ar.edu.utn.frba.ddsi.donaciones.repositories.memory.impl;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.humana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.juridica.PersonaJuridica;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete.DonanteRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.memory.GenericMemoryRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIDSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class DonanteRepositoryImplMemory extends GenericMemoryRepository<Donante> implements DonanteRepository {
    @Override
    public List<Donante> saveAll(List<Donante> donantes) {
        donantes.forEach(this::save);
        return donantes;
    }
    @Override
    public List<Donante> findByTipo(String tipo) {
        return entidades.stream().filter(donante -> {
            if("humano".equalsIgnoreCase(tipo.trim())) return donante instanceof PersonaHumana;
            if("juridico".equalsIgnoreCase(tipo.trim())) return donante instanceof PersonaJuridica;
            return false;
        }).toList();
    }
    @Override
    protected Long getID(Donante donante) {
        return donante.getId();
    }
    @Override
    protected void setID(Donante donante, Long id) {
        donante.setId(id);
    }
}
