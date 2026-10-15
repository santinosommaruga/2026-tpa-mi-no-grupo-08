package ar.edu.utn.frba.ddsi.repositories.spring;

import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DonanteRepositorySpringData extends JpaRepository<Donante, Long> {
}
