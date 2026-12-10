package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.item.ItemDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.TipoBienEnum;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.ItemDonacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.ItemDonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.BienService;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ItemDonacionServiceImplTest {

    @Test
    void getOrCreateRejectsPerishableItemWithoutExpirationDate() {
        ItemDonacionRepository repository = mock(ItemDonacionRepository.class);
        BienService bienService = mock(BienService.class);
        Bien bien = new Bien();
        bien.setTipoBien(TipoBienEnum.PERECEDERO);
        when(bienService.getBien(17L)).thenReturn(bien);

        ItemDonacionServiceImpl service = new ItemDonacionServiceImpl(repository, bienService);
        ItemDonacionRequest request = new ItemDonacionRequest(null, 17L, 1.0, false, null, null);

        assertThatThrownBy(() -> service.getOrCreate(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("fecha de vencimiento");
        verify(repository, never()).save(any(ItemDonacion.class));
    }
}
