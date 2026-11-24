package ar.edu.utn.frba.ddsi.services.impl;

import ar.edu.utn.frba.ddsi.dtos.DonacionEntregadaEvent;
import ar.edu.utn.frba.ddsi.dtos.ImpactoDonanteDTO;
import ar.edu.utn.frba.ddsi.dtos.ImpactoMensualDTO;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.Donacion;
import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
import ar.edu.utn.frba.ddsi.models.entities.Entrega.EntregaRecibida;
import ar.edu.utn.frba.ddsi.models.entities.Ranking.PosicionRanking;
import ar.edu.utn.frba.ddsi.repositories.DonanteRepository;
import ar.edu.utn.frba.ddsi.repositories.EntregaRecibidaRepository;
import ar.edu.utn.frba.ddsi.repositories.InsigniaRepository;
import ar.edu.utn.frba.ddsi.repositories.RankingRepository;
import ar.edu.utn.frba.ddsi.services.ImpactoService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.IntStream;

@Service
public class ImpactoServiceImpl implements ImpactoService {
    private static final ZoneId ZONA = ZoneId.of("America/Argentina/Buenos_Aires");
    // Meses que muestra el gráfico de evolución, contando el actual
    static final int MESES_EVOLUCION = 6;

    private final DonanteRepository donanteRepository;
    private final EntregaRecibidaRepository entregaRecibidaRepository;
    private final InsigniaRepository insigniaRepository;
    private final RankingRepository rankingRepository;

    public ImpactoServiceImpl(DonanteRepository donanteRepository, EntregaRecibidaRepository entregaRecibidaRepository,
                              InsigniaRepository insigniaRepository, RankingRepository rankingRepository) {
        this.donanteRepository = donanteRepository;
        this.entregaRecibidaRepository = entregaRecibidaRepository;
        this.insigniaRepository = insigniaRepository;
        this.rankingRepository = rankingRepository;
    }

    @Override
    @Transactional
    public void registrarEntrega(DonacionEntregadaEvent evento) {
        if (evento.idDonacion() == null || evento.idDonante() == null) return;
        LocalDate fecha = evento.fecha() == null ? LocalDate.now(ZONA) : evento.fecha().toLocalDate();
        entregaRecibidaRepository.save(new EntregaRecibida(evento.idDonacion(), evento.idDonante(),
                evento.idEntidadBeneficiaria(), fecha));
    }

    @Override
    @Transactional(readOnly = true)
    public ImpactoDonanteDTO impacto(Long idDonante) {
        Donante donante = donanteRepository.findById(idDonante);
        List<Donacion> donaciones = donante.getDonaciones() == null ? List.of() : donante.getDonaciones();
        List<EntregaRecibida> entregas = entregaRecibidaRepository.buscarPorDonante(idDonante);

        long bienes = donaciones.stream()
                .flatMap(d -> d.getItemsDonacion().stream())
                .mapToLong(item -> item.getCantidad() == null ? 0 : item.getCantidad())
                .sum();
        Optional<PosicionRanking> posicion = posicionEnElUltimoRanking(idDonante);

        return new ImpactoDonanteDTO(
                idDonante,
                donaciones.size(),
                entregas.size(),
                entregaRecibidaRepository.contarOrganizacionesAsistidas(idDonante),
                bienes,
                insigniaRepository.buscarInsigniasObtenidas(idDonante).size(),
                posicion.map(PosicionRanking::getPosicion).orElse(null),
                posicion.map(PosicionRanking::getMes).orElse(null),
                evolucion(donaciones, entregas, YearMonth.now(ZONA)));
    }

    // Del mes más viejo al actual, con 0 en los meses sin actividad para que el gráfico no tenga huecos
    List<ImpactoMensualDTO> evolucion(List<Donacion> donaciones, List<EntregaRecibida> entregas, YearMonth actual) {
        return IntStream.range(0, MESES_EVOLUCION)
                .mapToObj(i -> actual.minusMonths(MESES_EVOLUCION - 1 - i))
                .map(mes -> new ImpactoMensualDTO(mes,
                        donaciones.stream().map(Donacion::getFecha).filter(f -> esDelMes(f, mes)).count(),
                        entregas.stream().map(EntregaRecibida::getFecha).filter(f -> esDelMes(f, mes)).count()))
                .toList();
    }

    private boolean esDelMes(LocalDate fecha, YearMonth mes) {
        return fecha != null && YearMonth.from(fecha).equals(mes);
    }

    // El ranking más reciente en el que aparece el donante (no necesariamente el del último mes calculado)
    private Optional<PosicionRanking> posicionEnElUltimoRanking(Long idDonante) {
        return rankingRepository.mesesConRanking().stream()
                .filter(Objects::nonNull)
                .sorted(Comparator.reverseOrder())
                .map(mes -> rankingRepository.posicionDelDonante(mes, idDonante))
                .flatMap(Optional::stream)
                .findFirst();
    }
}
