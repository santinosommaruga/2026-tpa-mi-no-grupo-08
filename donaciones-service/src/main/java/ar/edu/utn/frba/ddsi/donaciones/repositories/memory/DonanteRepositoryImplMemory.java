package ar.edu.utn.frba.ddsi.donaciones.repositories.memory;

import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.humana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.juridica.PersonaJuridica;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.DonanteRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIDSecuencial;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
@AllArgsConstructor
public class DonanteRepositoryImplMemory implements DonanteRepository {
    private final GeneradorIDSecuencial generadorId = new GeneradorIDSecuencial();
    protected List<Donante> entidades = new ArrayList<>();

    protected Long getID(Donante donante) {
        return donante.getId();
    }
    protected void setID(Donante donante, Long id) {
        donante.setId(id);
    }

    @Override
    public List<Donante> findAll() {
        return new ArrayList<>(entidades);
    }
    @Override
    public Donante findByID(Long id) {
        return entidades.stream().filter(entidad -> this.getID(entidad).equals(id)).findFirst().orElseThrow(() -> new ResourceNotFoundException("No se encontró el ID " + id + " en el repositorio"));
    }
    @Override
    public List<Donante> findByID(List<Long> ids) {
        List<Donante> entidadesEncontradas = new ArrayList<>();
        if(ids == null || ids.isEmpty()) return entidadesEncontradas;
        ids.forEach(id -> {
            Donante entidad = findByID(id);
            entidadesEncontradas.add(entidad);
        });
        return entidadesEncontradas;
    }
    @Override
    public Donante save(Donante entidad) {
        if(getID(entidad) == null) {
            setID(entidad, generadorId.siguiente());
            entidades.add(entidad);
            return entidad;
        }
        delete(getID(entidad));
        entidades.add(entidad);
        return entidad;
    }
    @Override
    public void delete(Long id) {
        Donante entidad = findByID(id);
        entidades.remove(entidad);
    }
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
}
