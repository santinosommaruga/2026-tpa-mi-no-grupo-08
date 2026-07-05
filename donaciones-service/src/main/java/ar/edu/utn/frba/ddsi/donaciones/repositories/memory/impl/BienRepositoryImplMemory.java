package ar.edu.utn.frba.ddsi.donaciones.repositories.memory.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.bien.BienRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.TipoBien;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete.BienRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.memory.GenericMemoryRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.TipoBienHandler;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class BienRepositoryImplMemory extends GenericMemoryRepository<Bien> implements BienRepository {
    @Override
    protected Long getID(Bien bien) {
        return bien.getId();
    }
    @Override
    protected void setID(Bien bien, Long id) {
        bien.setId(id);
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
