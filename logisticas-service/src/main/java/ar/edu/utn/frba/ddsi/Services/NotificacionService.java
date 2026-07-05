package ar.edu.utn.frba.ddsi.Services;

import ar.edu.utn.frba.ddsi.models.entities.Entrega.Entrega;

public interface NotificacionService {

    public void avisarAdmins(Entrega entrega);

}
