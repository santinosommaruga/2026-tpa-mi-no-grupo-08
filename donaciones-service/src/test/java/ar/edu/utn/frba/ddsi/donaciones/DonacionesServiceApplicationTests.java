package ar.edu.utn.frba.ddsi.donaciones;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.TipoContactoEnum;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.humana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.juridica.PersonaJuridica;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.juridica.TipoJuridico;
import ar.edu.utn.frba.ddsi.donaciones.utils.ImportadorDonantesUtil;
import org.junit.jupiter.api.BeforeEach;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.*;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


@SpringBootTest
public class DonacionesServiceApplicationTests {

    String pathArchivoDonantes = "src/test/files/importacion donantes/donantes_import_20000_UTF8_BOM.csv";
    String pathArchivoDonantesReducido = "src/test/files/importacion donantes/donantes_import_20000_UTF8_BOM_subconjunto.csv";
    List<Donante> donantes;
    @Autowired
    private ImportadorDonantesUtil importadorDonantesUtil;

    private RestTestClient cliente;

    private PersonaHumana elDiego;
    private Contacto[] contactosDelDiego;

    private Bien bienNormal;
    private Bien bienUsado;
    private Bien bienNuevo;
    private Bien bienVencido;
    private Bien bienNoVencido;
    @Autowired
    private WebApplicationContext context;
    private MockMvc mockMvc;
    void setBienes(){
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
    void setDonantes() {
        donantes = new ArrayList<>();
    }
    void setContactos() {
        Contacto mailDelDiego = new Contacto(TipoContactoEnum.MAIL, "eldiego@barriletecosmico.com");
        Contacto whatsappDelDiego = new Contacto(TipoContactoEnum.WHATSAPP, "+54 10 1010-1010");
        Contacto telefonoDelDiego = new Contacto(TipoContactoEnum.TELEFONO, "+54 10 1010-1010");
        contactosDelDiego = new Contacto[TipoContactoEnum.values().length];
        contactosDelDiego[TipoContactoEnum.MAIL.ordinal()] = mailDelDiego;
        contactosDelDiego[TipoContactoEnum.TELEFONO.ordinal()] = telefonoDelDiego;
        contactosDelDiego[TipoContactoEnum.WHATSAPP.ordinal()] = whatsappDelDiego;
    }
    void setPersonas() {
        elDiego = new PersonaHumana("Diego Armando", "Maradona", 60, (long) 123456789, 'M', "Segurola y Havana 4310 7mo piso", contactosDelDiego);
    }
    void setMockMvc() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(context).build();

    }

    @BeforeEach
    void setupEnvironment() {
        this.setMockMvc();
        this.setDonantes();
        this.setBienes();
    }

    /*
    ---------------------------------------------------
    ------------> Importación de Donantes <------------
    ---------------------------------------------------
     */
    public void cantidadEsperadaIgualCantidadLeida(int cantidadDonantesCargados, int cantidadMaximaRegistro, String path, int cantidadEsperada){
        List<Donante> listaLeida = importadorDonantesUtil.importarDonantes(cantidadDonantesCargados,cantidadMaximaRegistro,path);
        assertThat(cantidadEsperada).isEqualTo(listaLeida.size());
    }
    @Test
    public void laCantidadDeDonantesSeCalculaBien() {
        int cantidadEsperada = 20000;
        int cantidadLeida = importadorDonantesUtil.obtenerCantidadDonantes(pathArchivoDonantes);
        assertThat(cantidadLeida).isEqualTo(cantidadEsperada);
    }
    @Test
    public void pudeImportarUnDonante() {
        int cantidadDonantesCargados = 0, cantidadMaximaRegistros = 1, cantidadEsperada = 1;
        cantidadEsperadaIgualCantidadLeida(cantidadDonantesCargados,cantidadMaximaRegistros,pathArchivoDonantesReducido,cantidadEsperada);
    }
    @Test
    public void pudeImportarMuchosDonantes() {
        int cantidadDonantesCargados = 0, cantidadMaximaRegistros = 3, cantidadEsperada = 3;
        cantidadEsperadaIgualCantidadLeida(cantidadDonantesCargados,cantidadMaximaRegistros,pathArchivoDonantesReducido,cantidadEsperada);
    }
    @Test
    public void algoritmoImportacionFuncionaOK() {
        int cantidadDonantesCargados = 0, cantidadMaximaRegistros = 1, cantidadEsperada = 3;
        List<Donante> listaLeida = importadorDonantesUtil.importarDonantes(cantidadDonantesCargados,cantidadMaximaRegistros,pathArchivoDonantes);
        assertThat(cantidadEsperada).isNotEqualTo(listaLeida.size());
    }
    @Test
    public void pudeImportarUnHumano() {
        int cantidadDonantesCargados = 0, cantidadMaximaRegistros = 3, cantidadEsperada = 1;
        List<Donante> listaLeida = importadorDonantesUtil.importarDonantes(cantidadDonantesCargados,cantidadMaximaRegistros,pathArchivoDonantesReducido);
        int cantidadLeidaHumanos = listaLeida.stream()
                .filter( donante -> donante.getTipoPersona() instanceof PersonaHumana)
                .toList()
                .size();
        assertThat(cantidadEsperada).isEqualTo(cantidadLeidaHumanos);
    }
    @Test
    public void pudeImportarUnJuridico() {
        int cantidadDonantesCargados = 0, cantidadMaximaRegistros = 3, cantidadEsperada = 2;
        List<Donante> listaLeida = importadorDonantesUtil.importarDonantes(cantidadDonantesCargados,cantidadMaximaRegistros,pathArchivoDonantesReducido);
        int cantidadLeidaJuridico = listaLeida.stream()
                .filter( donante -> donante.getTipoPersona() instanceof PersonaJuridica)
                .toList()
                .size();
        assertThat(cantidadEsperada).isEqualTo(cantidadLeidaJuridico);
    }
    @Test
    public void importeUnJuridicoDeTipoONG() {
        int cantidadDonantesCargados = 0, cantidadMaximaRegistros = 3, cantidadEsperada = 1;
        List<Donante> listaLeida = importadorDonantesUtil.importarDonantes(cantidadDonantesCargados, cantidadMaximaRegistros, pathArchivoDonantesReducido);
        List<Donante> cantidadLeidaJuridico = listaLeida.stream()
                .filter(donante -> donante.getTipoPersona() instanceof PersonaJuridica)
                .toList();
        int cantidadPersonaJuridicaONG = cantidadLeidaJuridico.stream()
                .map(donante -> (PersonaJuridica) donante.getTipoPersona())
                .filter(juridico -> juridico.getTipo() == TipoJuridico.ONG)
                .toList()
                .size();

        assertThat(cantidadEsperada).isEqualTo(cantidadPersonaJuridicaONG);
    }
    @Test
    public void importeUnJuridicoDeTipoEmpresa() {
        int cantidadDonantesCargados = 0, cantidadMaximaRegistros = 3, cantidadEsperada = 1;
        List<Donante> listaLeida = importadorDonantesUtil.importarDonantes(cantidadDonantesCargados, cantidadMaximaRegistros, pathArchivoDonantesReducido);
        List<Donante> cantidadLeidaJuridico = listaLeida.stream()
                .filter(donante -> donante.getTipoPersona() instanceof PersonaJuridica)
                .toList();
        int cantidadPersonaJuridicaEmpresa = cantidadLeidaJuridico.stream()
                .map(donante -> (PersonaJuridica) donante.getTipoPersona())
                .filter(juridico -> juridico.getTipo() == TipoJuridico.EMPRESA)
                .toList()
                .size();

        assertThat(cantidadEsperada).isEqualTo(cantidadPersonaJuridicaEmpresa);
    }
    @Test
    public void datosImportadosOk() {
        int cantidadDonantesCargados = 0, cantidadMaximaRegistros = 1;
        String nombre = "Ana Navarro", mail = "ananavarro3658@yahoo.com", telefono ="+541151819600";
        long dni = 28456905;
        Donante primerDonante = importadorDonantesUtil.importarDonantes(cantidadDonantesCargados,cantidadMaximaRegistros, pathArchivoDonantesReducido).getFirst();
        PersonaHumana humana = (PersonaHumana) primerDonante.getTipoPersona();
        assertThat(Objects.equals(humana.getNombreCompleto(), nombre));
        assertThat(Objects.equals(humana.getNumeroDocumento(), dni));
        assertThat(Objects.equals(humana.getMediosDeContacto().getContactos()[TipoContactoEnum.TELEFONO.ordinal()].getContacto(), telefono));
        assertThat(Objects.equals(humana.getMediosDeContacto().getContactos()[TipoContactoEnum.MAIL.ordinal()].getContacto(), mail));
    }
    @Test
    public void elMailImportadoEsPreferido() {
        int cantidadDonantesCargados = 0, cantidadMaximaRegistros = 1, cantidadEsperadaContactosPreferidos = 1;
        Donante primerDonante = importadorDonantesUtil.importarDonantes(cantidadDonantesCargados,cantidadMaximaRegistros, pathArchivoDonantesReducido).getFirst();
        PersonaHumana humana = (PersonaHumana) primerDonante.getTipoPersona();
        assertThat(Objects.equals(humana.contactar().size(),cantidadEsperadaContactosPreferidos));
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

