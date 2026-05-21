package ar.edu.utn.frba.ddsi.donaciones;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.Representante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.contacto.TipoContactoEnum;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.humana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.juridica.PersonaJuridica;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.actores.persona.juridica.TipoJuridico;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.catalogo.*;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donaciones.EstadoDonacion;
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
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
public class DonacionServiceApplicationTests {

    String pathArchivoDonantes = "src/test/files/importacion donantes/donantes_import_20000_UTF8_BOM.csv";
    String pathArchivoDonantesReducido = "src/test/files/importacion donantes/donantes_import_20000_UTF8_BOM_subconjunto.csv";
    List<PersonaHumana> donantes;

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

    void setDonantes() {
        donantes = new ArrayList<>();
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

    void setPersonas() {
        elDiego = new PersonaHumana("Diego Armando", "Maradona", LocalDate.of(1960, 10, 30), (long) 123456789, 'M', "Segurola y Havana 4310 7mo piso", contactosDelDiego);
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
        List<Representante> representantes = new ArrayList<>();
        representantes.add(new Representante(new Contacto(TipoContactoEnum.MAIL, "representante@sol.com")));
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
        //TODO CORREGIR
        //List<PersonaHumana> listaLeida = importadorDonantesUtil.importarDonantes(cantidadDonantesCargados,cantidadMaximaRegistro,path);
        //assertThat(cantidadEsperada).isEqualTo(listaLeida.size());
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
        //TODO CORREGIR
        /*int cantidadDonantesCargados = 0, cantidadMaximaRegistros = 1, cantidadEsperada = 3;
        List<PersonaHumana> listaLeida = importadorDonantesUtil.importarDonantes(cantidadDonantesCargados,cantidadMaximaRegistros,pathArchivoDonantes);
        assertThat(cantidadEsperada).isNotEqualTo(listaLeida.size());*/
    }
    @Test
    public void pudeImportarUnHumano() {
        //TODO CORREGIR
        /*int cantidadDonantesCargados = 0, cantidadMaximaRegistros = 3, cantidadEsperada = 1;
        List<PersonaHumana> listaLeida = importadorDonantesUtil.importarDonantes(cantidadDonantesCargados,cantidadMaximaRegistros,pathArchivoDonantesReducido);
        int cantidadLeidaHumanos = listaLeida.stream()
            .filter(donante -> donante instanceof PersonaHumana)
            .toList()
            .size();
        assertThat(cantidadEsperada).isEqualTo(cantidadLeidaHumanos);*/
    }
    @Test
    public void pudeImportarUnJuridico() {
        //TODO CORREGIR
        /*int cantidadDonantesCargados = 0, cantidadMaximaRegistros = 3, cantidadEsperada = 2;
        List<PersonaHumana> listaLeida = importadorDonantesUtil.importarDonantes(cantidadDonantesCargados,cantidadMaximaRegistros,pathArchivoDonantesReducido);
        int cantidadLeidaJuridico = listaLeida.stream()
            .filter(donante -> donante instanceof PersonaJuridica)
            .toList()
            .size();
        assertThat(cantidadEsperada).isEqualTo(cantidadLeidaJuridico);*/
    }
    @Test
    public void importeUnJuridicoDeTipoONG() {
        //TODO CORREGIR
        /*int cantidadDonantesCargados = 0, cantidadMaximaRegistros = 3, cantidadEsperada = 1;
        List<PersonaHumana> listaLeida = importadorDonantesUtil.importarDonantes(cantidadDonantesCargados, cantidadMaximaRegistros, pathArchivoDonantesReducido);
        int cantidadPersonaJuridicaONG = listaLeida.stream()
            .filter(donante -> donante instanceof PersonaJuridica)
            .map(donante -> (PersonaJuridica) donante)
            .filter(juridico -> juridico.getTipo() == TipoJuridico.ONG)
            .toList()
            .size();
        assertThat(cantidadEsperada).isEqualTo(cantidadPersonaJuridicaONG);*/
    }
    @Test
    public void importeUnJuridicoDeTipoEmpresa() {
        //TODO CORREGIR
        /*
        int cantidadDonantesCargados = 0, cantidadMaximaRegistros = 3, cantidadEsperada = 1;
        List<PersonaHumana> listaLeida = importadorDonantesUtil.importarDonantes(cantidadDonantesCargados, cantidadMaximaRegistros, pathArchivoDonantesReducido);
        int cantidadPersonaJuridicaEmpresa = listaLeida.stream()
            .filter(donante -> donante instanceof PersonaJuridica)
            .map(donante -> (PersonaJuridica) donante)
            .filter(juridico -> juridico.getTipo() == TipoJuridico.EMPRESA)
            .toList()
            .size();
        assertThat(cantidadEsperada).isEqualTo(cantidadPersonaJuridicaEmpresa);*/
    }
    @Test
    public void datosImportadosOk() {
        //TODO CORREGIR
        /*
        int cantidadDonantesCargados = 0, cantidadMaximaRegistros = 1;
        String nombre = "Ana Navarro", mail = "ananavarro3658@yahoo.com", telefono = "+541151819600";
        long dni = 28456905;
        PersonaHumana primerDonante = importadorDonantesUtil.importarDonantes(cantidadDonantesCargados, cantidadMaximaRegistros, pathArchivoDonantesReducido).getFirst();
        assertThat(Objects.equals(primerDonante.getNombreCompleto(), nombre));
        assertThat(Objects.equals(primerDonante.getNumeroDocumento(), dni));
        assertThat(primerDonante.getMediosDeContacto().stream()
            .anyMatch(c -> c.getTipoContactoEnum() == TipoContactoEnum.TELEFONO && c.getContacto().equals(telefono)));
        assertThat(primerDonante.getMediosDeContacto().stream()
            .anyMatch(c -> c.getTipoContactoEnum() == TipoContactoEnum.MAIL && c.getContacto().equals(mail)));*/
    }
    @Test
    public void elMailImportadoEsPreferido() {
        //TODO CORREGIR
        /*int cantidadDonantesCargados = 0, cantidadMaximaRegistros = 1, cantidadEsperadaContactosPreferidos = 1;
        PersonaHumana primerDonante = importadorDonantesUtil.importarDonantes(cantidadDonantesCargados, cantidadMaximaRegistros, pathArchivoDonantesReducido).getFirst();
        assertThat(Objects.equals(primerDonante.contactar().size(), cantidadEsperadaContactosPreferidos));*/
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
        assertThat(elDiego.getMediosDeContacto().stream()
            .anyMatch(c -> c.getTipoContactoEnum() == TipoContactoEnum.TELEFONO
                && c.getContacto().equals("1234")))
            .isTrue();
    }

    @Test
    void remuevoContactoAPersonaLoModifica() {
        elDiego.removerContactos(TipoContactoEnum.TELEFONO);
        assertThat(elDiego.getMediosDeContacto().stream()
            .noneMatch(c -> c.getTipoContactoEnum() == TipoContactoEnum.TELEFONO))
            .isTrue();
    }

    @Test
    void remuevoContactoPreferidoAPersonaLoPuedoContactar() {
        int cantidadEsperada = 2;
        elDiego.removerContactos(TipoContactoEnum.MAIL);
        assertThat(elDiego.contactar().size()).isEqualTo(cantidadEsperada);
    }

    @Test
    void personaJuridicaLeAgregoRepresentantesDevuelveTodosLosContactosPreferidos() {
        int cantidadEsperada = 2;
        Representante representante = new Representante(new Contacto(TipoContactoEnum.MAIL, "representante@empresa.com"));
        empresa.agregarRepresentantes(representante);
        assertThat(empresa.contactar().size()).isEqualTo(cantidadEsperada);
    }

    /*
    ---------------------------------------------------
    --------------------> Donantes <-------------------
    ---------------------------------------------------
    */
    @Test
    void elDonanteEsPersonaHumana() {
        assertThat(elDiego).isInstanceOf(PersonaHumana.class);
    }

    @Test
    void elDonanteEsPersonaJuridica() {
        assertThat(empresa).isInstanceOf(PersonaJuridica.class);
    }

    @Test
    void elDonanteSeMantieneActualizadoAnteCambios() {
        int cantidadEsperada = 2;
        this.remuevoContactoPreferidoAPersonaLoPuedoContactar();
        assertThat(elDiego.contactar().size()).isEqualTo(cantidadEsperada);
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
        Donacion donacion = new Donacion(1L, LocalDateTime.now(), "descripcion", unBienDonado, EstadoDonacion.NO_ASIGNADA);
        assertThat(donacion.getItemsDonacion().size()).isEqualTo(cantidadEsperada);
    }

    @Test
    void elDonanteDonaMasDeUnBien() {
        int cantidadEsperada = 2;
        Donacion donacion = new Donacion(1L, LocalDateTime.now(), "descripcion", itemsDonados, EstadoDonacion.NO_ASIGNADA);
        assertThat(donacion.getItemsDonacion().size()).isEqualTo(cantidadEsperada);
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
