package ar.edu.utn.frba.ddsi.clients;

import ar.edu.utn.frba.ddsi.clients.dto.CategoriaRemotaDTO;
import ar.edu.utn.frba.ddsi.clients.dto.DonacionSegmentadaRemotaDTO;
import ar.edu.utn.frba.ddsi.clients.dto.ItemDonacionRemotoDTO;
import ar.edu.utn.frba.ddsi.clients.dto.SubcategoriaRemotaDTO;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.Bien.Bien;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.Categoria.CategoriaBien;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.Categoria.SubcategoriaBien;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.Donacion;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.EstadoDonacion;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.ItemDonacion.ItemDonacion;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.ItemDonacion.Unidad;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component
public class DonacionRemotaMapper {

    public Donacion aDominio(DonacionSegmentadaRemotaDTO dto, SubcategoriaBien subcategoria) {
        Donacion donacion = new Donacion();
        donacion.setId(dto.idDonacionSegmentada());
        donacion.setFecha(dto.fechaRegistro());
        donacion.setEstado(mapEstado(dto.estado()));

        ItemDonacion item = new ItemDonacion();
        item.setId(dto.idDonacionSegmentada());
        item.setCantidad(dto.cantidad() == null ? 0L : (long) Math.floor(dto.cantidad()));
        item.setUnidad(mapUnidad(dto.unidad()));
        Long idBien = idBien(dto);
        if (idBien != null) {
            Bien bien = new Bien();
            bien.setId(idBien);
            bien.setSubcategoria(subcategoria);
            item.setBien(bien);
        }
        donacion.setItemsDonacion(new ArrayList<>(List.of(item)));
        return donacion;
    }

    private Long idBien(DonacionSegmentadaRemotaDTO dto) {
        if (dto.itemsADonar() == null) {
            return null;
        }
        return dto.itemsADonar().stream()
                .map(ItemDonacionRemotoDTO::idBien)
                .filter(Objects::nonNull)
                .findFirst()
                .orElse(null);
    }

    public SubcategoriaBien subcategoriaADominio(SubcategoriaRemotaDTO dto) {
        if (dto == null) {
            return null;
        }
        SubcategoriaBien sub = new SubcategoriaBien();
        sub.setId(dto.idSubcategoria());
        sub.setNombre(dto.nombre());
        sub.setCategoria(categoriaADominio(dto.categoriaResponse()));
        return sub;
    }

    private CategoriaBien categoriaADominio(CategoriaRemotaDTO dto) {
        if (dto == null) {
            return null;
        }
        CategoriaBien categoria = new CategoriaBien();
        categoria.setId(dto.idCategoria());
        categoria.setNombre(dto.nombre());
        return categoria;
    }

    private EstadoDonacion mapEstado(String estado) {
        if (estado == null) {
            return null;
        }
        try {
            return EstadoDonacion.valueOf(estado);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private Unidad mapUnidad(String unidad) {
        if (unidad == null) {
            return null;
        }
        try {
            return Unidad.valueOf(unidad.toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
