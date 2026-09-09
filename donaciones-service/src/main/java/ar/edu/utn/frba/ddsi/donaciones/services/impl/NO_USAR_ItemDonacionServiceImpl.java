package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.DonacionSegmentadaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.data.entregas.CambioEstadoEntregaDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.segmentada.DonacionSegmentadaRequest;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ConflictException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.trazabilidad.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.BienRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.HistorialEstadoDonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.ItemDonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.ItemDonacionService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class NO_USAR_ItemDonacionServiceImpl implements ItemDonacionService {
    private final ItemDonacionRepository itemDonacionRepository;
    private final BienRepository bienRepository;
    private final HistorialEstadoDonacionRepository historialEstadoDonacionRepository;

    @Override
    public DonacionSegmentadaResponse create(DonacionSegmentadaRequest request) {
        return null;
        /*
        TODO: CORREGIR
        validateRequest(request);
        Bien bien = bienRepository.findOrCreate(request.getBien());
        Unidad unidad = EnumHandler.getEnumValueOrThrow(Unidad.class, request.getUnidad());
        EstadoDonacion estadoInicial = EstadoDonacion.EN_DEPOSITO;
        ItemDonacion itemDonacion = new ItemDonacion(bien.getId(), request.getCantidad(), unidad, estadoInicial);
        ItemDonacion itemPersistido = itemDonacionRepository.save(itemDonacion);
        HistorialEstadoDonacion registroInicial = new HistorialEstadoDonacion(
                itemPersistido.getId(),
                estadoInicial,
                LocalDateTime.now(),
                "Donación registrada en depósito"
        );
        historialEstadoDonacionRepository.save(registroInicial);
        itemPersistido.getHistorialEstados().add(registroInicial);
        return toResponse(itemPersistido);*/
    }
    private void validateRequest(DonacionSegmentadaRequest request) {
        /*if
        todo revisar
        (request == null) throw new BusinessException("El body del Item Donado no debe ser nulo");
        if(request.getBien() == null) throw new BusinessException("El Item Donado debe contenter un bien");
        if(request.getCantidad() <= 0) throw  new BusinessException("La Cantidad del Bien debe ser mayor a 0");*/
    }
    private void validateUpdateEstadoRequest(CambioEstadoEntregaDonacionRequest request) {
        if(request == null) throw new BusinessException("El body del Item Donado no debe ser nulo");
        if(request.estado() == null) throw new BusinessException("El Estado del Item Donado no debe ser nulo");
    }
    @Override
    public DonacionSegmentadaResponse update(Long idItemDonacion, DonacionSegmentadaRequest request) {
        return null;
        /*
        TODO: CORREGIR EN BASE AL DOMINIO
        validateRequest(request);
        Bien bien = bienRepository.findOrCreate(request.getBien());
        Unidad unidad = EnumHandler.getEnumValueOrThrow(Unidad.class, request.getUnidad());
        EstadoDonacion estado = EnumHandler.getEnumValueOrThrow(EstadoDonacion.class, request.getEstado());
        ItemDonacion itemDonacion = itemDonacionRepository.findByID(idItemDonacion);
        itemDonacion.setIdBien(bien.getId());
        itemDonacion.setCantidad(request.getCantidad());
        itemDonacion.setUnidad(unidad);
        itemDonacion.setEstado(estado);
        return toResponse(itemDonacion);*/
    }
    @Override
    public List<DonacionSegmentadaResponse> findAll() {
        return null;
        //TODO CORREGIR
        //return itemDonacionRepository.findAll().stream().map(this::toResponse).toList();
    }
    @Override
    public DonacionSegmentadaResponse findByID(Long idItemDonacion) {
        return null;
        // TODO CORREGIR
        // return toResponse(itemDonacionRepository.findByID(idItemDonacion));
    }
    @Override
    public void delete(Long idItemDonacion) {
        //
        // TODO CORREGIR
        // itemDonacionRepository.delete(idItemDonacion);
    }
    /*@Override
    public ItemDonacionResponse toResponse(ItemDonacion itemDonacion) {
        List<HistorialEstadoDonacionResponse> historialEstados = new ArrayList<>();
        if (itemDonacion.getHistorialEstados() != null) {
            historialEstados = itemDonacion.getHistorialEstados().stream()
                    .map(historial ->
                        new HistorialEstadoDonacionResponse(
                            historial.getEstado().name(),
                            historial.getFechaHora(),
                            historial.getJustificacion()
                        )
                    )
                    .toList();
        }
        return new ItemDonacionResponse(
                itemDonacion.getId(),
                itemDonacion.getIdDonacion(),
                itemDonacion.getIdDonante(),
                itemDonacion.getIdBien(),
                itemDonacion.getCantidad(),
                itemDonacion.getUnidad().name(),
                itemDonacion.getEstado().name(),
                historialEstados
        );
    }*/
    @Override
    public DonacionSegmentadaResponse updateEstadoItemDonacion(Long idItemDonacion, CambioEstadoEntregaDonacionRequest request) {
        return null;
        /*
        TODO CORREGIR
        validateUpdateEstadoRequest(request);
        EstadoDonacion proximoEstado = EnumHandler.getEnumValueOrThrow(EstadoDonacion.class, request.estado());
        ItemDonacion itemDonacion = itemDonacionRepository.findByID(idItemDonacion);
        validateTransicionEstado(itemDonacion.getEstado(), proximoEstado);
        if (proximoEstado == EstadoDonacion.ENTREGA_FALLIDA && (request.justificacion() == null || request.justificacion().isEmpty())) {
            throw new BusinessException("Se debe proporcionar una justificación para la entrega fallida.");
        }
        itemDonacion.setEstado(proximoEstado);
        HistorialEstadoDonacion nuevoHistorial = new HistorialEstadoDonacion(
                itemDonacion.getId(),
                proximoEstado,
                LocalDateTime.now(),
                request.justificacion()
        );
        historialEstadoDonacionRepository.save(nuevoHistorial);
        itemDonacionRepository.save(itemDonacion);
        itemDonacion.getHistorialEstados().add(nuevoHistorial);
        return toResponse(itemDonacion);*/
    }
    @Override
    public void deleteByDonacionId(Long idDonacion) {
        // TODO CORREGIR
        //
        // itemDonacionRepository.deleteByDonacionId(idDonacion);
    }
    private void validateTransicionEstado(EstadoDonacion estadoActual, EstadoDonacion proximoEstado) {
        if (!estadoActual.puedeTransicionarA(proximoEstado)) {
            throw new ConflictException("No se puede transicionar del estado " + estadoActual + " al estado " + proximoEstado);
        }
    }
}
