package ar.edu.utn.frba.ddsi.DTOs;

import ar.edu.utn.frba.ddsi.models.entities.Entrega.EstadoEntrega;

public record ParadaHojaDeRutaDTO(
        Integer numero,
        String horaLlegadaEstimada,
        String idEntrega,
        String codigoEntrega,
        EstadoEntrega estadoEntrega,
        Long idDonacion,
        Long idEntidadBeneficiaria,
        String direccion,
        Double latitud,
        Double longitud,
        String motivoNoEntrega
) {
}