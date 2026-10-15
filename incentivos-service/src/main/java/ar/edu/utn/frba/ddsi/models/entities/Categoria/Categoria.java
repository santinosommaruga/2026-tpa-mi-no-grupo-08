package ar.edu.utn.frba.ddsi.models.entities.Categoria;

import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
import ar.edu.utn.frba.ddsi.models.entities.Mision.EstadoMision;
import ar.edu.utn.frba.ddsi.models.entities.Mision.Mision;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Entity @Table(name = "categoria")
public class Categoria {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "categoria_id")
    @OrderColumn(name = "orden")
    private List<Mision> misiones;

    @Enumerated(value = EnumType.STRING)
    @Column(name = "estado_categoria", nullable = false)
    private EstadoCategoria estado;

    @Enumerated(value = EnumType.STRING)
    @Column(name = "tipo_categoria", nullable = false)
    private TipoCategoria tipoCategoria;

    @Column(name = "fecha_inicio")
    private LocalDateTime fechaInicio;

    @Column(name = "fecha_completada")
    private LocalDateTime fechaCompletada;

    public void agregarMisiones(List<Mision> misiones){
        this.misiones.addAll(misiones);
    }

    public Categoria chequearCategoria(Donante donante) {
            if(this.estado == EstadoCategoria.ACTUAL && this.misionesDeCategoriaCompletadas()){
                this.estado = EstadoCategoria.COMPLETADA;
                this.fechaCompletada = LocalDateTime.now();
                return donante.getCategorias().stream()
                        .filter(categoria -> categoria.getEstado() == EstadoCategoria.BLOQUEADA)
                        .findFirst()
                        .map(siguiente -> {
                            siguiente.esLaActual();
                            return siguiente;
                        })
                        .orElse(this);
            }
        return this;
    }

    public boolean misionesDeCategoriaCompletadas(){
        return misiones != null && !misiones.isEmpty()
                && misiones.stream().allMatch(mision -> mision.getEstado() == EstadoMision.COMPLETADA);
    }

    public Mision misionActual(){
        return misiones.stream()
                       .filter(mision -> mision.getEstado() != EstadoMision.COMPLETADA)
                       .findFirst()
                       .orElse(null);

    }

    public void esLaActual(){
        this.estado = EstadoCategoria.ACTUAL;
        this.fechaInicio = LocalDateTime.now();
        Mision primera = this.misionActual();
        if (primera != null) {
            primera.iniciar();
        }
    }

}
