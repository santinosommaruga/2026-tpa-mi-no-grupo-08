package ar.edu.utn.frba.ddsi.donaciones;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.Representante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.TipoContactoEnum;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.humana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.juridica.PersonaJuridica;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.juridica.TipoJuridico;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.*;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.ItemDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.ItemNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.Plazo;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.SolicitudNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.TipoSolicitud;
import ar.edu.utn.frba.ddsi.donaciones.utils.ImportadorDonantesUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
public class DonacionServiceApplicationTests {

    String pathArchivoDonantes = "src/test/files/importacion donantes/donantes_import_20000_UTF8_BOM.csv";
    String pathArchivoDonantesReducido = "src/test/files/importacion donantes/donantes_import_20000_UTF8_BOM_subconjunto.csv";
    @Autowired
    private ImportadorDonantesUtil importadorDonantesUtil;

    private PersonaHumana elDiego;
    private List<Contacto> contactosDelDiego;

    private PersonaJuridica empresa;
    private List<Contacto> contactosEmpresa;

    private ItemDonacion itemDonado1;
    private ItemDonacion itemDonado2;
    private List<ItemDonacion> itemsDonados;

    private Categoria categoriaBienNormal;
    private Subcategoria subcategoriaNormal;

    private Categoria categoriaBienPerecederoVencido;
    private Subcategoria subcategoriaPerecederoVencido;

    private Categoria categoriaBienPerecederoNoVencido;
    private Subcategoria subcategoriaPerecederoNoVencido;

    private Categoria categoriaBienUsado;
    private Subcategoria subcategoriaUsado;

    private Categoria categoriaBienNuevo;
    private Subcategoria subcategoriaNuevo;

    private Bien bienNormal;
    private Bien bienUsado;
    private Bien bienNuevo;
    private Bien bienVencido;
    private Bien bienNoVencido;

    private EntidadBeneficiaria entidadBeneficiaria;

    private ItemNecesidad itemNecesitado1;
    private ItemNecesidad itemNecesitado2;
    private List<ItemNecesidad> itemsNecesitados;

    private SolicitudNecesidad solicitudNecesidadRecurrente;
    private SolicitudNecesidad solicitudNecesidadExtraordinaria;

    @Autowired
    private WebApplicationContext context;
    private MockMvc mockMvc;

    void setCategorias() {
        categoriaBienNormal = new Categoria(1L, "util escolar");
        categoriaBienPerecederoVencido = new Categoria(2L, "alimento fresco");
        categoriaBienPerecederoNoVencido = new Categoria(3L, "alimento no perecedero");
        categoriaBienUsado = new Categoria(4L, "ropa");
        categoriaBienNuevo = new Categoria(5L, "juguetes");
    }

    void setSubCategorias() {
        subcategoriaNormal = new Subcategoria(1L, "lapiz", categoriaBienNormal);
        subcategoriaPerecederoNoVencido = new Subcategoria(2L, "leche en polvo", categoriaBienPerecederoNoVencido);
        subcategoriaPerecederoVencido = new Subcategoria(3L, "milanesa de burro", categoriaBienPerecederoVencido);
        subcategoriaUsado = new Subcategoria(4L, "remera", categoriaBienUsado);
        subcategoriaNuevo = new Subcategoria(5L, "peluche", categoriaBienNuevo);
    }

    void setBienes() {
        bienNormal = new Bien(1L, "este es un bien normal", "", subcategoriaNormal, new TipoNormal());
        bienNoVencido = new Bien(2L, "este es un bien sin vencer", "", subcategoriaPerecederoNoVencido, new TipoPerecedero(LocalDate.of(2099, 12, 18)));
        bienVencido = new Bien(3L, "este es un bien vencido", "", subcategoriaPerecederoVencido, new TipoPerecedero(LocalDate.of(2022, 12, 18)));
        bienNuevo = new Bien(4L, "este es un bien nuevo", "", subcategoriaNuevo, new TipoEstadoUso(false));
        bienUsado = new Bien(5L, "este es un bien usado", "", subcategoriaUsado, new TipoEstadoUso(true));
    }


    void setContactos() {
        contactosDelDiego = new ArrayList<>();
        contactosDelDiego.add(new Contacto(TipoContactoEnum.MAIL, "eldiego@barriletecosmico.com"));
        contactosDelDiego.add(new Contacto(TipoContactoEnum.WHATSAPP, "+54 10 1010-1010"));
        contactosDelDiego.add(new Contacto(TipoContactoEnum.TELEFONO, "+54 10 1010-1010"));

        contactosEmpresa = new ArrayList<>();
        contactosEmpresa.add(new Contacto(TipoContactoEnum.MAIL, "empresa@empresa.com"));
        contactosEmpresa.add(new Contacto(TipoContactoEnum.WHATSAPP, "+54 12 3456-7890"));
        contactosEmpresa.add(new Contacto(TipoContactoEnum.TELEFONO, "+54 12 3456-7890"));
    }

    void setItemDonacion() {
        itemDonado1 = new ItemDonacion(1L, bienNormal, 5, Unidad.UNIDAD);
        itemDonado2 = new ItemDonacion(2L, bienUsado, 3, Unidad.UNIDAD);
        itemsDonados = new ArrayList<>();
        itemsDonados.add(itemDonado1);
        itemsDonados.add(itemDonado2);
    }

    void setEntidadBeneficiaria() {
        List<Representante> representantes = new ArrayList<>();
        //representantes.add(new Representante(new Contacto(TipoContactoEnum.MAIL, "representante@sol.com")));
        entidadBeneficiaria = new EntidadBeneficiaria(1L, "Un sol para los chicos", "Calle Falsa 123", representantes);
    }

    void setItemNecesidad() {
        itemNecesitado1 = new ItemNecesidad(bienNormal, 1, Unidad.UNIDAD);
        itemNecesitado2 = new ItemNecesidad(bienNuevo, 2, Unidad.UNIDAD);
        itemsNecesitados = new ArrayList<>();
        itemsNecesitados.add(itemNecesitado1);
        itemsNecesitados.add(itemNecesitado2);
    }

    void setSolicitudNecesidad() {
        solicitudNecesidadRecurrente = new SolicitudNecesidad(entidadBeneficiaria, itemsNecesitados, TipoSolicitud.RECURRENTE, Plazo.MENSUAL);
        solicitudNecesidadExtraordinaria = new SolicitudNecesidad(entidadBeneficiaria, itemsNecesitados, TipoSolicitud.EXTRAORDINARIO, Plazo.SEMANAL);
    }

    void setMockMvc() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @BeforeEach
    void setupEnvironment() {
        this.setCategorias();
        this.setSubCategorias();
        this.setMockMvc();
        this.setBienes();
        this.setContactos();
        this.setItemDonacion();
        this.setEntidadBeneficiaria();
        this.setItemNecesidad();
        this.setSolicitudNecesidad();
    }

    /*
    ---------------------------------------------------
    ------------------> Endpoint Web <-----------------
    ---------------------------------------------------
    */
    @Test
    void endpointFunciona() throws Exception {
        mockMvc.perform(get("/test"))
            .andExpect(status().isOk())
            .andExpect(content().string("Hola desde el Servicio de Donaciones!"));
    }
    /*
    ---------------------------------------------------
    -------------------> Donaciones <------------------
    ---------------------------------------------------
    */
    @Test
    void elDonanteDonaUnBien() {
        /*int cantidadEsperada = 1;
        List<ItemDonacion> unBienDonado = new ArrayList<>();
        unBienDonado.add(itemDonado1);
        Donacion donacion = new Donacion(1L, LocalDateTime.now(), "descripcion", unBienDonado, EstadoDonacion.NO_ASIGNADA);
        assertThat(donacion.getItemsDonacion().size()).isEqualTo(cantidadEsperada);*/
    }

    @Test
    void elDonanteDonaMasDeUnBien() {
        /*int cantidadEsperada = 2;
        Donacion donacion = new Donacion(1L, LocalDateTime.now(), "descripcion", itemsDonados, EstadoDonacion.NO_ASIGNADA);
        assertThat(donacion.getItemsDonacion().size()).isEqualTo(cantidadEsperada);*/
    }

    /*
    ---------------------------------------------------
    ---------------------> Bienes <--------------------
    ---------------------------------------------------
    */
    @Test
    void bienNormalSiempreDisponible() {
        assertThat(bienNormal.estaDisponible()).isTrue();
    }

    @Test
    void bienNoVencidoEstaDisponible() {
        assertThat(bienNoVencido.estaDisponible()).isTrue();
    }

    @Test
    void bienVencidoNoTieneQueEstarDisponible() {
        assertThat(bienVencido.estaDisponible()).isFalse();
    }

    @Test
    void bienNoUsadoEstaDisponible() {
        assertThat(bienNuevo.estaDisponible()).isTrue();
    }

    @Test
    void bienUsadoTieneQueNoEstarDisponible() {
        assertThat(bienUsado.estaDisponible()).isFalse();
    }

    /*
    ---------------------------------------------------
    --------------> Entidad Beneficiaria <-------------
    ---------------------------------------------------
    */
    @Test
    void laEntidadBeneficiariaTieneRepresentante() {
        int cantidadEsperada = 1;
        assertThat(entidadBeneficiaria.getRepresentantes().size()).isEqualTo(cantidadEsperada);
    }

    @Test
    void laEntidadBeneficiariaTieneSolicitudRecurrente() {
        int cantidadEsperada = 1;
        assertThat(entidadBeneficiaria.getNecesidades().stream()
            .filter(s -> s.getTipoSolicitud() == TipoSolicitud.RECURRENTE)
            .toList().size()).isEqualTo(cantidadEsperada);
    }

    @Test
    void laEntidadBeneficiariaTieneSolicitudExtraordinaria() {
        int cantidadEsperada = 1;
        assertThat(entidadBeneficiaria.getNecesidades().stream()
            .filter(s -> s.getTipoSolicitud() == TipoSolicitud.EXTRAORDINARIO)
            .toList().size()).isEqualTo(cantidadEsperada);
    }
}
