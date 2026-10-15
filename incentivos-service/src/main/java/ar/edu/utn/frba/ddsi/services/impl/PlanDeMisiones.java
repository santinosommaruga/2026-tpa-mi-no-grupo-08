package ar.edu.utn.frba.ddsi.services.impl;

import ar.edu.utn.frba.ddsi.models.entities.Categoria.Categoria;
import ar.edu.utn.frba.ddsi.models.entities.Categoria.EstadoCategoria;
import ar.edu.utn.frba.ddsi.models.entities.Categoria.TipoCategoria;
import ar.edu.utn.frba.ddsi.models.entities.Insignia.Insignia;
import ar.edu.utn.frba.ddsi.models.entities.Mision.EstadoMision;
import ar.edu.utn.frba.ddsi.models.entities.Mision.Mision;
import ar.edu.utn.frba.ddsi.models.entities.Mision.TipoMision.Completitud;
import ar.edu.utn.frba.ddsi.models.entities.Mision.TipoMision.DonacionesExitosas;
import ar.edu.utn.frba.ddsi.models.entities.Mision.TipoMision.HabilDonador;
import ar.edu.utn.frba.ddsi.models.entities.Mision.TipoMision.Racha;
import ar.edu.utn.frba.ddsi.repositories.InsigniaRepository;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class PlanDeMisiones {

    private final InsigniaRepository insigniaRepository;

    public PlanDeMisiones(InsigniaRepository insigniaRepository) {
        this.insigniaRepository = insigniaRepository;
    }

    public List<Categoria> categoriasIniciales() {
        Categoria colaborador = categoria(TipoCategoria.COLABORADOR, List.of(
                habilDonador(10, "Hábil Donador I"),
                completitud(2, "Completitud I")));
        Categoria sostenedor = categoria(TipoCategoria.SOSTENEDOR, List.of(
                racha(3, "Racha I"),
                donacionesExitosas(3, "Donaciones Exitosas I")));
        Categoria transformador = categoria(TipoCategoria.TRANSFORMADOR, List.of(
                racha(6, "Racha II"),
                completitud(4, "Completitud II"),
                donacionesExitosas(10, "Donaciones Exitosas II")));

        colaborador.esLaActual();
        return new ArrayList<>(List.of(colaborador, sostenedor, transformador));
    }

    private Categoria categoria(TipoCategoria tipo, List<Mision> misiones) {
        Categoria categoria = new Categoria();
        categoria.setTipoCategoria(tipo);
        categoria.setEstado(EstadoCategoria.BLOQUEADA);
        categoria.setMisiones(new ArrayList<>(misiones));
        return categoria;
    }

    private Mision habilDonador(int bienes, String insignia) {
        HabilDonador mision = new HabilDonador();
        mision.setCantidadBienesNecesaria(bienes);
        return inicializar(mision, insignia, "Hiciste una donación de más de " + bienes + " bienes");
    }

    private Mision completitud(int categorias, String insignia) {
        Completitud mision = new Completitud();
        mision.setCantidadCategoriasNecesarias(categorias);
        return inicializar(mision, insignia, "Donaste bienes de " + categorias + " categorías distintas");
    }

    private Mision racha(int meses, String insignia) {
        Racha mision = new Racha();
        mision.setCantidadMesesParaRacha(meses);
        return inicializar(mision, insignia, "Donaste " + meses + " meses seguidos");
    }

    private Mision donacionesExitosas(int cantidad, String insignia) {
        DonacionesExitosas mision = new DonacionesExitosas();
        mision.setCantidadDonacionesExitosasNecesarias(cantidad);
        return inicializar(mision, insignia, cantidad + " de tus donaciones llegaron a destino");
    }

    private Mision inicializar(Mision mision, String nombreInsignia, String texto) {
        mision.setEstado(EstadoMision.SIN_EMPEZAR);
        mision.setProgreso(0);
        mision.setInsignia(insigniaRepository.findByNombre(nombreInsignia)
                .orElseGet(() -> insigniaRepository.save(new Insignia(null, nombreInsignia, null, texto))));
        return mision;
    }
}
