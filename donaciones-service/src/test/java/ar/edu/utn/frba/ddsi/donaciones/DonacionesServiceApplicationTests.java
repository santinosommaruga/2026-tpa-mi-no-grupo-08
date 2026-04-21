package ar.edu.utn.frba.ddsi.donaciones;

import ar.edu.utn.frba.ddsi.donaciones.controllers.TestController;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.time.LocalDate;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

@SpringBootTest
public class DonacionesServiceApplicationTests {

    private RestTestClient cliente;
    private Bien bienNormal;
    private Bien bienUsado;
    private Bien bienNuevo;
    private Bien bienVencido;
    private Bien bienNoVencido;

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @BeforeEach
    void inicializacion(){
        TipoCategoria tipoCategoriaBienNormal = new Normal();
        Categoria categoriaBienNormal = new Categoria(1L,"util escolar",tipoCategoriaBienNormal);
        Subcategoria subcategoriaNormal = new Subcategoria(1L,"lapiz",categoriaBienNormal);
        bienNormal = new Bien(1L,"este es un bien normal","",subcategoriaNormal);

        TipoCategoria tipoCategoriaBienPerecederoVencido = new Perecedero(LocalDate.of(2022, 12, 18));
        TipoCategoria tipoCategoriaBienPerecederoNoVencido = new Perecedero(LocalDate.of(2099, 12, 18));

        Categoria categoriaBienPerecederoVencido = new Categoria(1L,"alimento fresco",tipoCategoriaBienPerecederoVencido);
        Categoria categoriaBienPerecederoNoVencido = new Categoria(1L,"alimento no perecedero",tipoCategoriaBienPerecederoNoVencido);

        Subcategoria subcategoriaPerecederoNoVencido = new Subcategoria(1L,"leche en polvo",categoriaBienPerecederoNoVencido);
        Subcategoria subcategoriaPerecederoVencido = new Subcategoria(1L,"milanesa de burro",categoriaBienPerecederoVencido);

        bienNoVencido = new Bien(1L,"este es un bien sin vencer","",subcategoriaPerecederoNoVencido);
        bienVencido = new Bien(1L,"este es un bien vencido","",subcategoriaPerecederoVencido);

        TipoCategoria tipoCategoriaBienUsado = new EstadoUso(true);
        TipoCategoria tipoCategoriaBienNuevo = new EstadoUso(false);

        Categoria categoriaBienUsado = new Categoria(1L,"ropa",tipoCategoriaBienUsado);
        Subcategoria subcategoriaUsado = new Subcategoria(1L,"remera",categoriaBienUsado);

        Categoria categoriaBienNuevo = new Categoria(1L,"juguetes",tipoCategoriaBienNuevo);
        Subcategoria subcategoriaNuevo = new Subcategoria(1L,"peluche",categoriaBienNuevo);

        bienNuevo = new Bien(1L,"este es un bien nuevo","",subcategoriaNuevo);
        bienUsado = new Bien(1L,"este es un bien usado","",subcategoriaUsado);
    }
    @Test
    void contextLoads(){
    }
    @Test
    void endpointFunciona() throws Exception {
        mockMvc.perform(get("/test"))
            .andExpect(status().isOk())
            .andExpect(content().string("Hola desde el Servicio de Donaciones!"));
    }

    @Test
    void bienNormalSiempreDisponible(){
        assertThat(bienNormal.estaDisponible()).isTrue();
    }

    @Test
    void bienNoVencidoEstaDisponible(){
        assertThat(bienNoVencido.estaDisponible()).isTrue();
    }

    @Test
    void bienVencidoNoTieneQueEstarDisponible(){
        assertThat(bienVencido.estaDisponible()).isFalse();
    }
    @Test
    void bienNoUsadoEstaDisponible(){
        assertThat(bienNuevo.estaDisponible()).isTrue();
    }

    @Test
    void bienUsadoTieneQueNoEstarDisponible(){
        assertThat(bienUsado.estaDisponible()).isFalse();
    }
}

