package ar.edu.utn.frba.ddsi.frontendserver.dto.donaciones;

import org.junit.jupiter.api.Test;
import org.springframework.beans.MutablePropertyValues;
import org.springframework.validation.DataBinder;

import static org.assertj.core.api.Assertions.assertThat;

class DonanteFormTest {

    @Test
    void enlazaLaContrasenaEnviadaPorElFormulario() {
        DonanteForm form = new DonanteForm();
        DataBinder binder = new DataBinder(form);

        binder.bind(new MutablePropertyValues().add("password", "MiClaveSegura123"));

        assertThat(binder.getBindingResult().hasErrors()).isFalse();
        assertThat(form.getPassword()).isEqualTo("MiClaveSegura123");
    }
}
