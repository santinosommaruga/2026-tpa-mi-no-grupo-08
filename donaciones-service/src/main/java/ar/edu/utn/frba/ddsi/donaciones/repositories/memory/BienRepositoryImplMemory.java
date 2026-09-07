package ar.edu.utn.frba.ddsi.donaciones.repositories.memory;

import ar.edu.utn.frba.ddsi.donaciones.dto.bien.BienRequest;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.TipoBien;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.BienRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIDSecuencial;
import ar.edu.utn.frba.ddsi.donaciones.utils.TipoBienHandler;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
@AllArgsConstructor
public class BienRepositoryImplMemory implements BienRepository {
    private final GeneradorIDSecuencial generadorId = new GeneradorIDSecuencial();
    protected List<Bien> entidades = new ArrayList<>();

    protected Long getID(Bien bien) {
        return bien.getId();
    }
    protected void setID(Bien bien, Long id) {
        bien.setId(id);
    }


    @Override
    public List<Bien> findAll() {
        return new ArrayList<>(entidades);
    }
    @Override
    public Bien findByID(Long id) {
        return entidades.stream().filter(entidad -> this.getID(entidad).equals(id)).findFirst().orElseThrow(() -> new ResourceNotFoundException("No se encontró el ID " + id + " en el repositorio"));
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
        Bien entidad = findByID(id);
        entidades.remove(entidad);
    }
    @Override
    public Bien findOrCreate(BienRequest bienRequest) {
        if (bienRequest.id() != null) {
            Bien bienExistente = this.findByID(bienRequest.id());
            if (bienExistente != null) {
                return bienExistente;
            }
        }
        Optional<Bien> bienEncontrado = this.findAll().stream()
                .filter(bien -> bien.getDescripcion().equalsIgnoreCase(bienRequest.descripcion()) &&
                        bien.getIdSubcategoria() == bienRequest.subcategoria().id())
                .findFirst();
        if (bienEncontrado.isPresent()) {
            return bienEncontrado.get();
        }
        TipoBien tipoBienDominio = TipoBienHandler.getTipoBienOrThrow(bienRequest.tipoBien(), bienRequest.fechaVencimiento(), bienRequest.usado());
        Bien nuevoBien = new Bien(
                bienRequest.subcategoria().id(),
                bienRequest.descripcion(),
                bienRequest.path_foto(),
                tipoBienDominio
        );
        return this.save(nuevoBien);
    }
}
