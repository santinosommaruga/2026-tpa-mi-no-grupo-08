package ar.edu.utn.frba.ddsi.repositories;

import ar.edu.utn.frba.ddsi.models.entities.Entrega.EntregaRecibida;

import java.util.List;

public interface EntregaRecibidaRepository {
    public EntregaRecibida save(EntregaRecibida entrega);
    public List<EntregaRecibida> buscarPorDonante(Long idDonante);
    public long contarOrganizacionesAsistidas(Long idDonante);
}
