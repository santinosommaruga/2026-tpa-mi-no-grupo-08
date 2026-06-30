package ar.edu.utn.frba.ddsi.clients;

import ar.edu.utn.frba.ddsi.clients.dto.*;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.Bien.Bien;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.Categoria.CategoriaBien;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.Categoria.SubcategoriaBien;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.Donacion;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.EstadoDonacion;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.ItemDonacion.ItemDonacion;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DonacionRemotaMapper {

    public Donacion aDominio(DonacionRemotaDTO dto) {
        Donacion donacion = new Donacion();
        donacion.setUuid(dto.id());
        donacion.setFecha(dto.fecha() == null ? null : dto.fecha().toLocalDate());
        donacion.setEstado(mapEstado(dto.estadoDonacion()));
        donacion.setItemsDonacion(
                dto.itemsDonacion() == null ? List.of()
                        : dto.itemsDonacion().stream().map(this::itemADominio).toList());
        return donacion;
    }

    private EstadoDonacion mapEstado(String estado) {
        if (estado == null) {
            return null;
        }
        try {
            return EstadoDonacion.valueOf(estado);
        } catch (IllegalArgumentException e) {
            // Estado que incentivos no modela todavia (lo ignoramos para el calculo)
            return null;
        }
    }

    private ItemDonacion itemADominio(ItemDonacionRemotoDTO dto) {
        ItemDonacion item = new ItemDonacion();
        item.setId(dto.id());
        item.setCantidad((long) dto.cantidad());
        item.setBien(bienADominio(dto.bien()));
        return item;
    }

    private Bien bienADominio(BienRemotoDTO dto) {
        if (dto == null) {
            return null;
        }
        Bien bien = new Bien();
        bien.setId(dto.id());
        bien.setSubcategoria(subcategoriaADominio(dto.subcategoria()));
        return bien;
    }

    private SubcategoriaBien subcategoriaADominio(SubcategoriaRemotaDTO dto) {
        if (dto == null) {
            return null;
        }
        SubcategoriaBien sub = new SubcategoriaBien();
        sub.setId(dto.id());
        sub.setNombre(dto.nombre());
        sub.setCategoria(categoriaADominio(dto.categoria()));
        return sub;
    }

    private CategoriaBien categoriaADominio(CategoriaRemotaDTO dto) {
        if (dto == null) {
            return null;
        }
        CategoriaBien categoria = new CategoriaBien();
        categoria.setId(dto.id());
        categoria.setNombre(dto.nombre());
        return categoria;
    }
}