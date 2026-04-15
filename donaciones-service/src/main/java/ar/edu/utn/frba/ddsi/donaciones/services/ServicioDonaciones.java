package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.instances.RepositorioDonante;
import ar.edu.utn.frba.ddsi.donaciones.utils.ImportadorDonantesUtil;
import lombok.AllArgsConstructor;

import java.util.List;

@AllArgsConstructor
public class ServicioDonaciones {
    ImportadorDonantesUtil importadorUtil;
    RepositorioDonante repositorioDonante;
    public void importarDonantes(String pathArchivo) {
        int topeRegistros = 1000;
        int cantidadDonantesCargados = 0;
        int cantidadDonantesTotal = importadorUtil.obtenerCantidadDonantes(pathArchivo);
        int cantidadMaximaRegistros = Math.min(topeRegistros, cantidadDonantesTotal);
        while(cantidadDonantesCargados < cantidadDonantesTotal){
            List<Donante> donantes = importadorUtil.importarDonantes(cantidadDonantesCargados, cantidadMaximaRegistros, pathArchivo);
            repositorioDonante.almacenar(donantes.toArray(Donante[]::new));
            cantidadDonantesCargados+=cantidadMaximaRegistros;
            cantidadMaximaRegistros = Math.min(cantidadMaximaRegistros, cantidadDonantesTotal - cantidadDonantesCargados);
        }
    }
}
