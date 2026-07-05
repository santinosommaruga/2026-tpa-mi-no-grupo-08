package ar.edu.utn.frba.ddsi.models.entities.Donante;

import ar.edu.utn.frba.ddsi.models.entities.Categoria.Categoria;
import ar.edu.utn.frba.ddsi.models.entities.Categoria.EstadoCategoria;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.Donacion;
import ar.edu.utn.frba.ddsi.models.entities.Insignia.Insignia;
import ar.edu.utn.frba.ddsi.models.entities.Mision.EstadoMision;
import ar.edu.utn.frba.ddsi.models.entities.Mision.Mision;
import ar.edu.utn.frba.ddsi.models.entities.Notificacion.MedioNotificacion;
import lombok.*;

import java.time.YearMonth;
import java.util.List;

@Data
public class Donante {
    private Long id;
    private List<Categoria> categorias;
    private Boolean insigniasVisibles;
    private List<Donacion> donaciones;
    private String nombreUsuario;
    private String contacto;
    private MedioNotificacion medioNotificacion;

    public void agregarCategoria(Categoria categoria){
        categorias.add(categoria);
    }

    public Categoria categoriaActual(){
        return categorias.stream().filter(categoria -> categoria.getEstado() == EstadoCategoria.ACTUAL).toList().getFirst();
    }

    public Integer cantidadMisionesCompletadasEnElMes(YearMonth mes){
        return (int) categorias.stream()
                .flatMap(c -> c.getMisiones().stream())
                .filter(m -> m.getEstado() == EstadoMision.COMPLETADA)
                .map(Mision::getFechaCompletada)
                .filter(fecha -> fecha != null)
                .map(YearMonth::from)
                .filter(f -> f.equals(mes))
                .count();
    }

}
