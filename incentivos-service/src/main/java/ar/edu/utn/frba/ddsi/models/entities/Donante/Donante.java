package ar.edu.utn.frba.ddsi.models.entities.Donante;

import ar.edu.utn.frba.ddsi.models.entities.Categoria.Categoria;
import ar.edu.utn.frba.ddsi.models.entities.Categoria.EstadoCategoria;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.Donacion;
import ar.edu.utn.frba.ddsi.models.entities.Mision.EstadoMision;
import ar.edu.utn.frba.ddsi.models.entities.Mision.Mision;
import ar.edu.utn.frba.ddsi.models.entities.Notificacion.MedioNotificacion;
import jakarta.persistence.*;
import lombok.Data;

import java.time.YearMonth;
import java.util.List;

@Data
@Entity
@Table(name = "donante")
public class Donante {
    @Id // mismo id que el donante en el servicio de Donaciones
    private Long id;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "donante_id")
    @OrderColumn(name = "orden")
    private List<Categoria> categorias;
    private Boolean insigniasVisibles;

    @OneToMany
    @JoinColumn(name = "donante_id")
    private List<Donacion> donaciones;

    @Column(name = "nombre_usuario")
    private String nombreUsuario;
    private String contacto;
    @Enumerated(EnumType.STRING)
    @Column(name = "medio_notificacion")
    private MedioNotificacion medioNotificacion;
    //TODO: hay que agregarlo al diagrama de clases, habria que persistira?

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
