package ar.edu.utn.frba.ddsi.Services;

import ar.edu.utn.frba.ddsi.DTOs.HojaDeRutaDTO;

public interface ChoferService {
    HojaDeRutaDTO hojaDeRuta(Long idChofer);
    void registrarEntregaFallida(Long idChofer, String idEntrega, String motivo);
}
