package ar.edu.utn.frba.ddsi.frontendserver.services;

import ar.edu.utn.frba.ddsi.frontendserver.clients.DonacionesClient;
import ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones.DonanteForm;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class DonacionesServiceRegistrarDonanteTest {

    @Mock
    private DonacionesClient donacionesClient;

    @Mock
    private FotoStorageService fotoStorageService;

    private DonacionesService donacionesService;

    @BeforeEach
    void setUp() {
        donacionesService = new DonacionesService(donacionesClient, fotoStorageService);
    }

    @Test
    void registrarDonanteHumanoIgnoraDatosJuridicosYRecortaContacto() {
        DonanteForm form = new DonanteForm();
        form.setTipoDonante("HUMANO");
        form.setNombre("Ana");
        form.setApellido("Pérez");
        form.setDocumento("12345678");
        form.setGenero("F");
        form.setRazonSocial("Empresa cargada antes");
        form.setTipoJuridico("EMPRESA");
        form.setRubro("Alimentos");
        form.setMail(" ana@example.com ");
        form.setTelefono(" 1122334455 ");

        donacionesService.registrarDonanteDesdeAdministracion(form);

        ArgumentCaptor<Object> requestCaptor = ArgumentCaptor.forClass(Object.class);
        verify(donacionesClient).crearDonanteDesdeAdministracion(requestCaptor.capture());
        Map<?, ?> request = (Map<?, ?>) requestCaptor.getValue();
        assertThat(request.get("nombreORazonSocial")).isEqualTo("Ana Pérez");
        assertThat(request.get("mail")).isEqualTo("ana@example.com");
        assertThat(request.get("telefono")).isEqualTo("1122334455");
        assertThat(request.get("tipoJuridico")).isEqualTo("");
        assertThat(request.get("rubro")).isEqualTo("");
        assertThat(request.get("genero")).isEqualTo('F');
    }

    @Test
    void registrarDonanteJuridicoNoReutilizaDatosHumanos() {
        DonanteForm form = new DonanteForm();
        form.setTipoDonante("JURIDICO");
        form.setNombre("Nombre cargado antes");
        form.setApellido("Apellido cargado antes");
        form.setGenero("F");
        form.setRazonSocial("Fundación DonaTrack");
        form.setTipoJuridico("ONG");
        form.setRubro("Alimentos");
        form.setDocumento("30-12345678-9");
        form.setMail(" contacto@example.com ");

        donacionesService.registrarDonanteDesdeAdministracion(form);

        ArgumentCaptor<Object> requestCaptor = ArgumentCaptor.forClass(Object.class);
        verify(donacionesClient).crearDonanteDesdeAdministracion(requestCaptor.capture());
        Map<?, ?> request = (Map<?, ?>) requestCaptor.getValue();
        assertThat(request.get("nombreORazonSocial")).isEqualTo("Fundación DonaTrack");
        assertThat(request.get("numeroDocumentoOCuil")).isEqualTo(30123456789L);
        assertThat(request.get("tipoJuridico")).isEqualTo("ONG");
        assertThat(request.get("rubro")).isEqualTo("Alimentos");
        assertThat(request.get("genero")).isEqualTo("X");
        assertThat(request.get("mail")).isEqualTo("contacto@example.com");
    }
}
