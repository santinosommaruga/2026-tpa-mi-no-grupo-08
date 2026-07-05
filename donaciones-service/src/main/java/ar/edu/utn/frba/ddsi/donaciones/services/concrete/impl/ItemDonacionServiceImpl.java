package ar.edu.utn.frba.ddsi.donaciones.services.concrete.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.HistorialEstadoDonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.ItemDonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.EstadoItemDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.itemDonacion.ItemDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ConflictException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.Unidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.itemDonacion.EstadoItemDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.itemDonacion.HistorialEstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.itemDonacion.ItemDonacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete.BienRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete.HistorialEstadoDonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.concrete.ItemDonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.concrete.interfaces.ItemDonacionService;
import ar.edu.utn.frba.ddsi.donaciones.utils.EnumHandler;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
public class ItemDonacionServiceImpl implements ItemDonacionService {
    private final ItemDonacionRepository itemDonacionRepository;
    private final BienRepository bienRepository;
    private final HistorialEstadoDonacionRepository historialEstadoDonacionRepository;

    @Override
    public ItemDonacionResponse create(ItemDonacionRequest request) {
        validateRequest(request);
        Bien bien = bienRepository.findOrCreate(request.getBien());
        Unidad unidad = EnumHandler.getEnumValueOrThrow(Unidad.class, request.getUnidad());
        EstadoItemDonacion estadoInicial = EstadoItemDonacion.EN_DEPOSITO;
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
        return toResponse(itemPersistido);
    }
    private void validateRequest(ItemDonacionRequest request) {
        if(request == null) throw new BusinessException("El body del Item Donado no debe ser nulo");
        if(request.getBien() == null) throw new BusinessException("El Item Donado debe contenter un bien");
        if(request.getCantidad() <= 0) throw  new BusinessException("La Cantidad del Bien debe ser mayor a 0");
    }
    private void validateUpdateEstadoRequest(EstadoItemDonacionRequest request) {
        if(request == null) throw new BusinessException("El body del Item Donado no debe ser nulo");
        if(request.estado() == null) throw new BusinessException("El Estado del Item Donado no debe ser nulo");
    }
    @Override
    public ItemDonacionResponse update(Long idItemDonacion, ItemDonacionRequest request) {
        validateRequest(request);
        Bien bien = bienRepository.findOrCreate(request.getBien());
        Unidad unidad = EnumHandler.getEnumValueOrThrow(Unidad.class, request.getUnidad());
        EstadoItemDonacion estado = EnumHandler.getEnumValueOrThrow(EstadoItemDonacion.class, request.getEstado());
        ItemDonacion itemDonacion = itemDonacionRepository.findByID(idItemDonacion);
        itemDonacion.setIdBien(bien.getId());
        itemDonacion.setCantidad(request.getCantidad());
        itemDonacion.setUnidad(unidad);
        itemDonacion.setEstado(estado);
        return toResponse(itemDonacion);
    }
    @Override
    public List<ItemDonacionResponse> findAll() {
        return itemDonacionRepository.findAll().stream().map(this::toResponse).toList();
    }
    @Override
    public ItemDonacionResponse findByID(Long idItemDonacion) {
        return toResponse(itemDonacionRepository.findByID(idItemDonacion));
    }
    @Override
    public void delete(Long idItemDonacion) {
        itemDonacionRepository.delete(idItemDonacion);
    }
    @Override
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
    }
    @Override
    public ItemDonacionResponse updateEstadoItemDonacion(Long idItemDonacion, EstadoItemDonacionRequest request) {
        validateUpdateEstadoRequest(request);
        EstadoItemDonacion proximoEstado = EnumHandler.getEnumValueOrThrow(EstadoItemDonacion.class, request.estado());
        ItemDonacion itemDonacion = itemDonacionRepository.findByID(idItemDonacion);
        validateTransicionEstado(itemDonacion.getEstado(), proximoEstado);
        if (proximoEstado == EstadoItemDonacion.ENTREGA_FALLIDA && (request.justificacion() == null || request.justificacion().isEmpty())) {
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
        return toResponse(itemDonacion);
    }
    @Override
    public void deleteByDonacionId(Long idDonacion) {
        itemDonacionRepository.deleteByDonacionId(idDonacion);
    }
    private void validateTransicionEstado(EstadoItemDonacion estadoActual, EstadoItemDonacion proximoEstado) {
        if (!estadoActual.puedeTransicionarA(proximoEstado)) {
            throw new ConflictException("No se puede transicionar del estado " + estadoActual + " al estado " + proximoEstado);
        }
    }
}
