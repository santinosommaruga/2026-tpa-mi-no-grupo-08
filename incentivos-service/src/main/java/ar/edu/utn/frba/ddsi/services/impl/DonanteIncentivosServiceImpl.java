package ar.edu.utn.frba.ddsi.services.impl;

import ar.edu.utn.frba.ddsi.dtos.AltaDonanteRequest;
import ar.edu.utn.frba.ddsi.dtos.MetricasDonanteDTO;
import ar.edu.utn.frba.ddsi.dtos.MisionActualDTO;
import ar.edu.utn.frba.ddsi.exceptions.ConflictException;
import ar.edu.utn.frba.ddsi.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.models.entities.Categoria.Categoria;
import ar.edu.utn.frba.ddsi.models.entities.Categoria.EstadoCategoria;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.Donacion;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.EstadoDonacion;
import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
import ar.edu.utn.frba.ddsi.models.entities.Mision.EstadoMision;
import ar.edu.utn.frba.ddsi.models.entities.Mision.Mision;
import ar.edu.utn.frba.ddsi.repositories.DonanteRepository;
import ar.edu.utn.frba.ddsi.services.DonanteIncentivosService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class DonanteIncentivosServiceImpl implements DonanteIncentivosService {
    private static final ZoneId ZONA = ZoneId.of("America/Argentina/Buenos_Aires");

    private final DonanteRepository donanteRepository;
    private final PlanDeMisiones planDeMisiones;

    public DonanteIncentivosServiceImpl(DonanteRepository donanteRepository, PlanDeMisiones planDeMisiones) {
        this.donanteRepository = donanteRepository;
        this.planDeMisiones = planDeMisiones;
    }

    @Override
    @Transactional
    public void registrar(AltaDonanteRequest request) {
        if (request == null || request.id() == null) {
            throw new IllegalArgumentException("El id del donante es obligatorio");
        }
        if (donanteRepository.existsById(request.id())) {
            throw new ConflictException("El donante " + request.id() + " ya está registrado en incentivos");
        }
        Donante donante = new Donante();
        donante.setId(request.id());
        donante.setNombreUsuario(request.nombreUsuario());
        donante.setContacto(request.contacto());
        donante.setMedioNotificacion(request.medioNotificacion());
        donante.setInsigniasVisibles(true);
        donante.setDonaciones(new ArrayList<>());
        donante.setCategorias(planDeMisiones.categoriasIniciales());
        donanteRepository.save(donante);
    }

    @Override
    @Transactional(readOnly = true)
    public MetricasDonanteDTO metricas(Long idDonante) {
        Donante donante = donanteRepository.findById(idDonante);
        YearMonth periodo = YearMonth.now(ZONA);
        List<Donacion> donaciones = donante.getDonaciones() == null ? List.of() : donante.getDonaciones();
        List<Donacion> delPeriodo = donaciones.stream()
                .filter(d -> d.getFecha() != null && YearMonth.from(d.getFecha()).equals(periodo))
                .toList();

        long bienes = donaciones.stream()
                .flatMap(d -> d.getItemsDonacion().stream())
                .mapToLong(item -> item.getCantidad() == null ? 0 : item.getCantidad())
                .sum();
        long categoriasDistintas = donaciones.stream()
                .flatMap(d -> d.getItemsDonacion().stream())
                .filter(item -> item.getBien() != null && item.getBien().getSubcategoria() != null
                        && item.getBien().getSubcategoria().getCategoria() != null)
                .map(item -> item.getBien().getSubcategoria().getCategoria().getId())
                .filter(Objects::nonNull)
                .distinct()
                .count();
        long misionesTotales = donante.getCategorias().stream()
                .flatMap(c -> c.getMisiones().stream())
                .filter(m -> m.getEstado() == EstadoMision.COMPLETADA)
                .count();
        Categoria actual = categoriaActual(donante);

        return new MetricasDonanteDTO(
                idDonante,
                actual == null ? null : actual.getTipoCategoria(),
                periodo,
                delPeriodo.size(),
                donaciones.size(),
                delPeriodo.stream().filter(d -> d.getEstado() == EstadoDonacion.ENTREGADA).count(),
                donaciones.stream().filter(d -> d.getEstado() == EstadoDonacion.ENTREGADA).count(),
                bienes,
                categoriasDistintas,
                donante.cantidadMisionesCompletadasEnElMes(periodo),
                misionesTotales);
    }

    @Override
    @Transactional(readOnly = true)
    public MisionActualDTO misionActual(Long idDonante) {
        Donante donante = donanteRepository.findById(idDonante);
        Categoria categoria = categoriaActual(donante);
        Mision mision = categoria == null ? null : categoria.misionActual();
        if (mision == null) {
            throw new ResourceNotFoundException("El donante " + idDonante + " no tiene una misión en curso");
        }
        int progreso = mision.getProgreso() == null ? 0 : mision.getProgreso();
        return new MisionActualDTO(mision.getId(), mision.getClass().getSimpleName(), categoria.getTipoCategoria(),
                mision.getEstado(), progreso, 100 - progreso, mision.getFechaIniciada());
    }

    @Override
    @Transactional
    public void cambiarVisibilidadInsignias(Long idDonante, boolean visibles) {
        Donante donante = donanteRepository.findById(idDonante);
        donante.setInsigniasVisibles(visibles);
        donanteRepository.save(donante);
    }

    private Categoria categoriaActual(Donante donante) {
        return donante.getCategorias().stream()
                .filter(c -> c.getEstado() == EstadoCategoria.ACTUAL)
                .findFirst()
                .orElse(null);
    }
}
