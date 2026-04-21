package ar.edu.utn.frba.ddsi.donaciones;

import ar.edu.utn.frba.ddsi.donaciones.controllers.TestController;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.client.RestTestClient;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class DonacionesServiceApplicationTests {

    private RestTestClient cliente;
    @Autowired
    private Bien bienNormal;
    private Bien bienEstadoUso;
    private Bien bienPerecedero;


    @BeforeEach
    void inicializacion(){
        TipoCategoria tipoCategoriaBienNormal = new Normal();
        Categoria categoriaBienNormal = new Categoria(1L,"util escolar",tipoCategoriaBienNormal);
        Subcategoria subcategoriaNormal = new Subcategoria(1L,"lapiz",categoriaBienNormal);
        bienNormal = new Bien(1L,"este es un bien normal","",subcategoriaNormal);

    }

    @Test
    void contextLoads(){
    }
    @Test
    void endpointFunciona() {
        cliente = RestTestClient.bindToController(new TestController()).build();
        assertThat(cliente.get().uri("/test")
                .exchange()
                .expectStatus().isOk());
    }
    @Test
    void bienNormalSiempreDisponible(){
        assertThat(bienNormal.estaDisponible());
    }
}
