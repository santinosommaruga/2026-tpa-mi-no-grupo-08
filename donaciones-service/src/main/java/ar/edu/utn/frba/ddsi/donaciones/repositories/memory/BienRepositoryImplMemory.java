package ar.edu.utn.frba.ddsi.donaciones.repositories.memory;

import ar.edu.utn.frba.ddsi.donaciones.dto.bien.BienRequest;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.tipos.TipoBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.BienRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIDSecuencial;
import ar.edu.utn.frba.ddsi.donaciones.utils.TipoBienHandler;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Repository
@AllArgsConstructor
public class BienRepositoryImplMemory implements BienRepository {
    private final GeneradorIDSecuencial generadorId = new GeneradorIDSecuencial();
    protected List<Bien> entidades = new ArrayList<>();

    @Override
    public Bien create(Subcategoria subcategoria, String descripcion, String path_foto, TipoBien tipoBien) {
        Bien bien = new Bien(
                generadorId.siguiente(),
                subcategoria,
                descripcion,
                path_foto,
                tipoBien
        );
        this.save(bien);
        return bien;
    }
    @Override
    public Bien update(Long id, Subcategoria subcategoria, String descripcion, String path_foto, TipoBien tipoBien) {
        Bien bien = this.findByID(id);
        bien.setSubcategoria(subcategoria);
        bien.setDescripcion(descripcion);
        bien.setPath_foto(path_foto);
        bien.setTipoBien(tipoBien);
        this.save(bien);
        return bien;
    }
    @Override
    public List<Bien> findAll() {
        return new ArrayList<>(entidades);
    }
    @Override
    public Bien findByID(Long id) {
        return entidades.stream().filter(entidad -> entidad.getId().equals(id)).findFirst().orElseThrow(() -> new ResourceNotFoundException("No se encontró el ID " + id + " en el repositorio"));
    }
    @Override
    public List<Bien> findByID(List<Long> ids) {
        List<Bien> entidadesEncontradas = new ArrayList<>();
        if(ids == null || ids.isEmpty()) return entidadesEncontradas;
        ids.forEach(id -> {
            Bien entidad = findByID(id);
            entidadesEncontradas.add(entidad);
        });
        return entidadesEncontradas;
    }
    @Override
    public Bien save(Bien entidad) {
        if(entidad.getId() == null) {
            entidad.setId(generadorId.siguiente());
            entidades.add(entidad);
            return entidad;
        }
        delete(entidad.getId());
        entidades.add(entidad);
        return entidad;
    }
    @Override
    public void delete(Long id) {
        Bien entidad = findByID(id);
        entidades.remove(entidad);
    }
}
