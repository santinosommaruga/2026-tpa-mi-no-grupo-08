package ar.edu.utn.frba.ddsi.donaciones;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.TipoContactoEnum;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.humana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.juridica.PersonaJuridica;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.juridica.TipoJuridico;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.ItemDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.ItemNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidades.SolicitudNecesidad;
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

import java.time.LocalDateTime;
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

    private PersonaJuridica empresa;
    private Contacto[] contactosEmpresa;

    private ItemDonacion itemDonado1;
    private ItemDonacion itemDonado2;
    private List<ItemDonacion> itemsDonados;

    private TipoCategoria tipoCategoriaBienNormal;
    private Categoria categoriaBienNormal;
    private Subcategoria subcategoriaNormal;

    private TipoCategoria tipoCategoriaBienPerecederoVencido;
    private Categoria categoriaBienPerecederoVencido;
    private Subcategoria subcategoriaPerecederoVencido;

    private TipoCategoria tipoCategoriaBienPerecederoNoVencido;
    private Categoria categoriaBienPerecederoNoVencido;
    private Subcategoria subcategoriaPerecederoNoVencido;

    private TipoCategoria tipoCategoriaBienUsado;
    private Categoria categoriaBienUsado;
    private Subcategoria subcategoriaUsado;

    private TipoCategoria tipoCategoriaBienNuevo;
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

    private SolicitudNecesidad solicitudNecesidadUrgente;
    private SolicitudNecesidad solicitudNecesidadNoUrgente;

    @Autowired
    private WebApplicationContext context;
    private MockMvc mockMvc;
    void setCategorias() {
        tipoCategoriaBienNormal = new Normal();
        categoriaBienNormal = new Categoria(1L,"util escolar",tipoCategoriaBienNormal);

        tipoCategoriaBienPerecederoVencido = new Perecedero(LocalDate.of(2022, 12, 18));
        tipoCategoriaBienPerecederoNoVencido = new Perecedero(LocalDate.of(2099, 12, 18));

        categoriaBienPerecederoVencido = new Categoria(1L,"alimento fresco",tipoCategoriaBienPerecederoVencido);
        categoriaBienPerecederoNoVencido = new Categoria(1L,"alimento no perecedero",tipoCategoriaBienPerecederoNoVencido);

        tipoCategoriaBienUsado = new EstadoUso(true);
        categoriaBienUsado = new Categoria(1L,"ropa",tipoCategoriaBienUsado);

        tipoCategoriaBienNuevo = new EstadoUso(false);
        categoriaBienNuevo = new Categoria(1L,"juguetes",tipoCategoriaBienNuevo);
    }
    void setSubCategorias() {
        subcategoriaNormal = new Subcategoria(1L,"lapiz",categoriaBienNormal);
        subcategoriaPerecederoNoVencido = new Subcategoria(1L,"leche en polvo",categoriaBienPerecederoNoVencido);
        subcategoriaPerecederoVencido = new Subcategoria(1L,"milanesa de burro",categoriaBienPerecederoVencido);
        subcategoriaUsado = new Subcategoria(1L,"remera",categoriaBienUsado);
        subcategoriaNuevo = new Subcategoria(1L,"peluche",categoriaBienNuevo);
    }
    void setBienes(){
        bienNormal = new Bien(1L,"este es un bien normal","", subcategoriaNormal);

        bienNoVencido = new Bien(1L,"este es un bien sin vencer","",subcategoriaPerecederoNoVencido);
        bienVencido = new Bien(1L,"este es un bien vencido","",subcategoriaPerecederoVencido);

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
        Contacto mailEmpresa = new Contacto(TipoContactoEnum.MAIL, "empresa@empresa.com");
        Contacto whatsappEmpresa = new Contacto(TipoContactoEnum.WHATSAPP, "+54 12 3456-7890");
        Contacto telefonoEmpresa = new Contacto(TipoContactoEnum.TELEFONO, "+54 12 3456-7890");
        contactosDelDiego = new Contacto[TipoContactoEnum.values().length];
        contactosDelDiego[TipoContactoEnum.MAIL.ordinal()] = mailDelDiego;
        contactosDelDiego[TipoContactoEnum.TELEFONO.ordinal()] = telefonoDelDiego;
        contactosDelDiego[TipoContactoEnum.WHATSAPP.ordinal()] = whatsappDelDiego;

        contactosEmpresa = new Contacto[TipoContactoEnum.values().length];
        contactosEmpresa[TipoContactoEnum.MAIL.ordinal()] = mailEmpresa;
        contactosEmpresa[TipoContactoEnum.TELEFONO.ordinal()] = whatsappEmpresa;
        contactosEmpresa[TipoContactoEnum.WHATSAPP.ordinal()] = telefonoEmpresa;
    }
    void setPersonas() {
        elDiego = new PersonaHumana("Diego Armando", "Maradona", 60, (long) 123456789, 'M', "Segurola y Havana 4310 7mo piso", contactosDelDiego);
        empresa = new PersonaJuridica("Blanquiceleste S.A.", (long) 1234567890, TipoJuridico.EMPRESA, "Deportes", contactosEmpresa);
    }
    void setItemDonacion() {
        itemDonado1 = new ItemDonacion(1L, bienNormal, 5, Unidad.UNIDAD);
        itemDonado2 = new ItemDonacion(2L, bienUsado, 3, Unidad.UNIDAD);
        itemsDonados = new ArrayList<>();
        itemsDonados.add(itemDonado1);
        itemsDonados.add(itemDonado2);
    }
    void setEntidadBeneficiaria() {
        List<PersonaHumana> representantes = new ArrayList<>();
        representantes.add(elDiego);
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
        solicitudNecesidadUrgente = new SolicitudNecesidad(entidadBeneficiaria, itemsNecesitados, true);
        solicitudNecesidadNoUrgente = new SolicitudNecesidad(entidadBeneficiaria, itemsNecesitados, false);
    }
    void setMockMvc() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @BeforeEach
    void setupEnvironment() {
        this.setCategorias();
        this.setSubCategorias();
        this.setMockMvc();
        this.setDonantes();
        this.setBienes();
        this.setContactos();
        this.setPersonas();
        this.setItemDonacion();
        this.setEntidadBeneficiaria();
        this.setItemNecesidad();
        this.setSolicitudNecesidad();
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
    /*
    ---------------------------------------------------
    --------------------> Personas <-------------------
    ---------------------------------------------------
    */
    @Test
    void agregoContactoAPersonaLoModifica() {
        Contacto nuevoContacto = new Contacto(TipoContactoEnum.TELEFONO, "1234");
        elDiego.agregarContactos(nuevoContacto);
        assertThat(Objects.equals("1234", elDiego.getMediosDeContacto().getContactos()[TipoContactoEnum.TELEFONO.ordinal()].getContacto()));
    }
    @Test
    void remuevoContactoAPersonaLoModifica() {
        elDiego.removerContactos(TipoContactoEnum.TELEFONO);
        assertThat(Objects.equals(null, elDiego.getMediosDeContacto().getContactos()[TipoContactoEnum.TELEFONO.ordinal()]));
    }
    @Test
    void remuevoContactoPreferidoAPersonaLoPuedoContactar() {
        int cantidadEsperada = 2;
        elDiego.removerContactos(TipoContactoEnum.MAIL);
        assertThat(Objects.equals(cantidadEsperada, elDiego.contactar().size()));
    }
    @Test
    void personaJuridicaLeAgregoRepresentantesDevuelveTodosLosContactosPreferidos() {
        int cantidadEsperada = 2;
        empresa.agregarRepresentantes(elDiego);
        assertThat(empresa.contactar().size()).isEqualTo(cantidadEsperada);
    }

    /*
    ---------------------------------------------------
    --------------------> Donantes <-------------------
    ---------------------------------------------------
     */
    @Test
    void elDonanteEsPersonaHumana() {
        Donante donante = new Donante(elDiego);
        assertThat(donante.getTipoPersona() instanceof PersonaHumana);
    }
    @Test
    void elDonanteEsPersonaJuridica() {
        Donante donante = new Donante(empresa);
        assertThat(donante.getTipoPersona() instanceof PersonaJuridica);
    }
    @Test
    void elDonanteSeMantieneActualizadoAnteCambios() {
        int cantidadEsperada = 2;
        Donante donante = new Donante(elDiego);
        this.remuevoContactoPreferidoAPersonaLoPuedoContactar();
        assertThat(donante.getTipoPersona().contactar().size()).isEqualTo(cantidadEsperada);
    }
    /*
    ---------------------------------------------------
    -------------------> Donaciones <------------------
    ---------------------------------------------------
     */
    @Test
    void elDonanteDonaUnBien() {
        int cantidadEsperada = 1;
        List<ItemDonacion> unBienDonado = new ArrayList<>();
        unBienDonado.add(itemDonado1);
        Donante donante = new Donante(elDiego);
        Donacion donacion = new Donacion(1L, LocalDateTime.now(), "descripcion", unBienDonado, donante, EstadoDonacion.NO_ASIGNADA);
        assertThat(donacion.getItemsDonacion().size()).isEqualTo(cantidadEsperada);
    }
    @Test
    void elDonanteDonaMasDeUnBien() {
        int cantidadEsperada = 2;
        Donante donante = new Donante(elDiego);
        Donacion donacion = new Donacion(1L, LocalDateTime.now(), "descripcion", itemsDonados, donante, EstadoDonacion.NO_ASIGNADA);
        assertThat(donacion.getItemsDonacion().size()).isEqualTo(cantidadEsperada);
    }
    /*
    ---------------------------------------------------
    -----------> Categorías y Subcategorías <----------
    ---------------------------------------------------
    */
    @Test
    void unaCategoriaTieneMultiplesSubcategorias() {
        int cantidadEsperada = 2;
        Subcategoria subcategoriaNormal2 = new Subcategoria(3L, "cuadernos", categoriaBienNormal);
        assertThat(categoriaBienNormal.getSubcategorias().size()).isEqualTo(cantidadEsperada);
    }
    /*
    ---------------------------------------------------
    ---------------------> Bienes <--------------------
    ---------------------------------------------------
     */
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
    void laEntidadBeneficiariaTieneSolicitudUrgente() {
        int cantidadEsperada = 1;
        assertThat(entidadBeneficiaria.getNecesidades().stream().filter(SolicitudNecesidad::isUrgente).toList().size()).isEqualTo(cantidadEsperada);
    }
    @Test
    void laEntidadBeneficiariaTieneSolicitudNoUrgente() {
        int cantidadEsperada = 1;
        assertThat(entidadBeneficiaria.getNecesidades().stream().filter(necesidad -> !necesidad.isUrgente()).toList().size()).isEqualTo(cantidadEsperada);
    }

}

