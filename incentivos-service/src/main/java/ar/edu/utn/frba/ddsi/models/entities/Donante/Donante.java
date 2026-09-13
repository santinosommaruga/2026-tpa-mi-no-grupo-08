package ar.edu.utn.frba.ddsi.models.entities.Donante;

import ar.edu.utn.frba.ddsi.models.entities.Categoria.Categoria;
import ar.edu.utn.frba.ddsi.models.entities.Categoria.EstadoCategoria;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.Donacion;
import ar.edu.utn.frba.ddsi.models.entities.Mision.EstadoMision;
import ar.edu.utn.frba.ddsi.models.entities.Mision.Mision;
import ar.edu.utn.frba.ddsi.models.entities.Notificacion.MedioNotificacion;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import lombok.Data;

import java.time.YearMonth;
import java.util.List;

@Data
@Entity
@Table(name = "donante")
public class Donante {
    @Id
    private Long id;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "donante_id")
    @OrderColumn(name = "orden")
    private List<Categoria> categorias;

    @Column(name = "insignias_visibles")
    private Boolean insigniasVisibles;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "donante_id")
    private List<Donacion> donaciones;

    @Column(name = "nombre_usuario")
    private String nombreUsuario;

    @Column(name = "contacto")
    private String contacto;

    @Enumerated(EnumType.STRING)
    @Column(name = "medio_notificacion")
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