package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.item.ColeccionItemDonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.item.ItemDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.item.ItemDonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.TipoBienEnum;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.Dimensiones;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.ItemDonacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.ItemDonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.BienService;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.ItemDonacionService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@AllArgsConstructor
class ItemDonacionServiceImpl implements ItemDonacionService {

    private final ItemDonacionRepository itemDonacionRepository;
    private final BienService bienService;

    @Override
    public ItemDonacionResponse create(ItemDonacionRequest request) {
        validateRequest(request);
        ItemDonacion item = getOrCreate(request);
        return toResponse(item);
    }

    @Override
    public ItemDonacionResponse update(Long id, ItemDonacionRequest request) {
        validateRequest(request);
        ItemDonacion item = getItemDonacion(id);

        if (request.idBien() != null) {
            Bien bien = bienService.getBien(request.idBien());
            validarFechaVencimiento(bien, request.fechaVencimiento() != null
                    ? request.fechaVencimiento() : item.getFechaVencimiento());
            item.setBien(bien);
        } else {
            validarFechaVencimiento(item.getBien(), request.fechaVencimiento() != null
                    ? request.fechaVencimiento() : item.getFechaVencimiento());
        }
        validarVencimientoNoPasado(item.getBien(), request.fechaVencimiento());
        if (request.cantidad() != null) item.setCantidad(request.cantidad());
        if (request.usado() != null) item.setUsado(request.usado());
        if (request.fechaVencimiento() != null) item.setFechaVencimiento(request.fechaVencimiento());
        if (request.path_foto() != null) item.setPath_foto(request.path_foto());
        if (request.peso() != null) item.setPeso(request.peso());
        if (request.alto() != null && request.ancho() != null && request.profundidad() != null) {
            item.setDimensiones(new Dimensiones(request.alto(), request.ancho(), request.profundidad()));
        }

        item = itemDonacionRepository.save(item);
        return toResponse(item);
    }

    @Override
    public ColeccionItemDonacionResponse findAll() {
        return toResponse(itemDonacionRepository.findAll());
    }

    @Override
    public ItemDonacionResponse findByID(Long id) {
        return toResponse(getItemDonacion(id));
    }

    @Override
    public ColeccionItemDonacionResponse findByBien(Long idBien) {
        Bien bien = bienService.getBien(idBien);
        return toResponse(itemDonacionRepository.findByBien(bien.getId()));
    }

    @Override
    public ItemDonacion getOrCreate(ItemDonacionRequest request) {
        if (request == null) return null;
        if (request.idItemDonacion() != null) {
            ItemDonacion existente = itemDonacionRepository.findByID(request.idItemDonacion());
            if (existente != null) {
                validarFechaVencimiento(existente.getBien(), existente.getFechaVencimiento());
                return existente;
            }
        }

        if (request.idBien() == null) {
            throw new BusinessException("El idBien no puede ser nulo al crear un ItemDonacion");
        }

        Bien bien = bienService.getBien(request.idBien());
        validarFechaVencimiento(bien, request.fechaVencimiento());
        validarVencimientoNoPasado(bien, request.fechaVencimiento());
        ItemDonacion nuevoItem = new ItemDonacion(
                null,
                bien,
                request.cantidad() != null ? request.cantidad() : 1,
                request.usado() != null ? request.usado() : false,
                request.fechaVencimiento(),
                request.path_foto()
        );
        nuevoItem.setPeso(request.peso());
        if (request.alto() != null || request.ancho() != null || request.profundidad() != null) {
            nuevoItem.setDimensiones(new Dimensiones(request.alto(), request.ancho(), request.profundidad()));
        }
        return itemDonacionRepository.save(nuevoItem);
    }

    @Override
    public List<ItemDonacion> getOrCreateList(List<ItemDonacionRequest> requests) {
        if (requests == null || requests.isEmpty()) return List.of();
        return requests.stream().map(this::getOrCreate).toList();
    }

    @Override
    public ItemDonacion getItemDonacion(Long id) {
        ItemDonacion item = itemDonacionRepository.findByID(id);
        if (item == null) {
            throw new ResourceNotFoundException("El ItemDonacion con ID " + id + " no se encuentra en el repositorio");
        }
        return item;
    }

    @Override
    public List<ItemDonacion> getItemsDonacion(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return List.of();
        return itemDonacionRepository.findByID(ids);
    }

    @Override
    public void delete(Long id) {
        getItemDonacion(id); // Valida que exista antes de eliminar
        itemDonacionRepository.delete(id);
    }

    @Override
    public ItemDonacionResponse toResponse(ItemDonacion item) {
        if (item == null) return null;
        return new ItemDonacionResponse(
                item.getId(),
                item.getBien() != null ? item.getBien().getId() : null,
                item.getBien() != null ? item.getBien().getDescripcion() : null,
                item.getCantidad(),
                item.getUsado(),
                item.getFechaVencimiento(),
                item.getPath_foto()
        );
    }

    @Override
    public ColeccionItemDonacionResponse toResponse(List<ItemDonacion> items) {
        if (items == null) return new ColeccionItemDonacionResponse(List.of());
        return new ColeccionItemDonacionResponse(items.stream().map(this::toResponse).toList());
    }

    private void validateRequest(ItemDonacionRequest request) {
        if (request == null) throw new BusinessException("El body de la request no debe ser nulo");
    }

    private void validarFechaVencimiento(Bien bien, LocalDate fechaVencimiento) {
        if (bien != null && bien.getTipoBien() == TipoBienEnum.PERECEDERO && fechaVencimiento == null) {
            throw new BusinessException("La fecha de vencimiento es obligatoria para los bienes perecederos");
        }
    }

    private void validarVencimientoNoPasado(Bien bien, LocalDate fechaVencimiento) {
        if (bien != null && bien.getTipoBien() == TipoBienEnum.PERECEDERO
            && fechaVencimiento != null && fechaVencimiento.isBefore(LocalDate.now())) {
            throw new BusinessException("La fecha de vencimiento no puede ser anterior a la fecha actual");
        }
    }
}
