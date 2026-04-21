package ar.edu.utn.frba.ddsi.donaciones;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.contacto.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.donaciones.utils.ImportadorDonantesUtil;
import org.junit.jupiter.api.BeforeEach;
import ar.edu.utn.frba.ddsi.donaciones.controllers.TestController;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;


@SpringBootTest
public class DonacionesServiceApplicationTests {

    String pathArchivoDonantes = "src/test/files/importacion donantes/donantes_import_20000_UTF8_BOM.csv";
    String pathArchivoDonantesReducido = "src/test/files/importacion donantes/donantes_import_20000_UTF8_BOM_subconjunto.csv";
    List<Donante> donantes;
    @Autowired
    private ImportadorDonantesUtil importadorDonantesUtil;

    @BeforeEach
    void setUp(){
        donantes = new ArrayList<>();
    }


    private RestTestClient cliente;
    private Bien bienNormal;
    private Bien bienUsado;
    private Bien bienNuevo;
    private Bien bienVencido;
    private Bien bienNoVencido;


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
    public void laCantidadDeDonantesSeCalculaBien() {
        int cantidadEsperada = 20000;
        int cantidadLeida = importadorDonantesUtil.obtenerCantidadDonantes(pathArchivoDonantes);
        assertThat(cantidadLeida).isEqualTo(cantidadEsperada);
    }
    @Test
    public void pudeImportarUnDonante() {
        long identificadorEsperado = 28456905;
        String nombreEsperado = "Ana Navarro";
        String mailEsperado = "ananavarro3658@yahoo.com";
        String telefonoEsperado = "+541151819600";
        int cantidadDonantesCargados = 0, cantidadMaximaRegistros = 1;
        donantes = importadorDonantesUtil.importarDonantes(cantidadDonantesCargados, cantidadMaximaRegistros, pathArchivoDonantes);
        assertThat(donantes.getFirst().getNombre()).isEqualTo(nombreEsperado);
        assertThat(donantes.getFirst().getIdentificador()).isEqualTo(identificadorEsperado);
        assertThat(donantes.getFirst().getContactos()).extracting(Contacto::getContacto).contains(mailEsperado);
        assertThat(donantes.getFirst().getContactos()).extracting(Contacto::getContacto).contains(telefonoEsperado);
    }
    @Test
    public void pudeImportarMuchosDonantes() {
        int cantidadEsperada = 10, cantidadDonantesCargados = 0, cantidadMaximaRegistros = 10;
        donantes = importadorDonantesUtil.importarDonantes(cantidadDonantesCargados, cantidadMaximaRegistros, pathArchivoDonantes);
        assertThat(donantes.size()).isEqualTo(cantidadEsperada);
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

