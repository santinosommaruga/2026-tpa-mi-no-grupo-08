package ar.edu.utn.frba.ddsi.donaciones;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.contacto.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.contacto.TipoContactoEnum;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.DonanteBuilder;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.instances.RepositorioDonante;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.types.RepositorioMemoria;
import ar.edu.utn.frba.ddsi.donaciones.services.ServicioDonaciones;
import ar.edu.utn.frba.ddsi.donaciones.utils.ImportadorDonantesUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class DonacionesServiceApplicationTests {

    String pathArchivoDonantes = "src/test/files/importacion donantes/donantes_import_20000_UTF8_BOM.csv";
    String pathArchivoDonantesReducido = "src/test/files/importacion donantes/donantes_import_20000_UTF8_BOM_subconjunto.csv";
    List<Donante> donantes;
    @Autowired
    private ImportadorDonantesUtil importadorDonantesUtil;
    @Autowired
    private RepositorioDonante repositorioDonante;
    private ServicioDonaciones servicioDonaciones;

    @BeforeEach
    void setUp(){
        donantes = new ArrayList<>();
        repositorioDonante.setRepositorio(new RepositorioMemoria<Donante>());
        servicioDonaciones = new ServicioDonaciones(importadorDonantesUtil, repositorioDonante);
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
    public void pudeAlmacenarUnDonante() {
        int cantidadDonantesCargados = 0, cantidadMaximaRegistros = 1, donantesEsperados = 1;
        donantes = importadorDonantesUtil.importarDonantes(cantidadDonantesCargados, cantidadMaximaRegistros, pathArchivoDonantes);
        repositorioDonante.almacenar(donantes.getFirst());
        assertThat(repositorioDonante.obtenerElementos().size()).isEqualTo(donantesEsperados);
    }
    @Test
    public void pudeRemoverUnDonanteIdRepositorio() {
        long idARemover = 0;
        int cantidadDonantesCargados = 0, cantidadMaximaRegistros = 1, donantesEsperados = 0;
        donantes = importadorDonantesUtil.importarDonantes(cantidadDonantesCargados, cantidadMaximaRegistros, pathArchivoDonantes);
        Donante donanteARemover = donantes.getFirst();
        repositorioDonante.almacenar(donanteARemover);
        repositorioDonante.remover(idARemover);
        assertThat(repositorioDonante.obtenerElementos().size()).isEqualTo(donantesEsperados);
    }
    @Test
    public void pudeRemoverUnDonantePorAtributo() {
        long documentoARemover = 28456905;
        int cantidadDonantesCargados = 0, cantidadMaximaRegistros = 1, donantesEsperados = 0;
        donantes = importadorDonantesUtil.importarDonantes(cantidadDonantesCargados, cantidadMaximaRegistros, pathArchivoDonantes);
        Donante donanteARemover = donantes.getFirst();
        repositorioDonante.almacenar(donanteARemover);
        repositorioDonante.remover(donante -> donante.getIdentificador() == documentoARemover);
        assertThat(repositorioDonante.obtenerElementos().size()).isEqualTo(donantesEsperados);
    }
    @Test
    public void pudeBuscarUnDonantePorIdRepositorio() {
        long idBuscado = 0;
        int cantidadDonantesCargados = 0, cantidadMaximaRegistros = 1;
        donantes = importadorDonantesUtil.importarDonantes(cantidadDonantesCargados, cantidadMaximaRegistros, pathArchivoDonantes);
        repositorioDonante.almacenar(donantes.getFirst());
        assertThat(repositorioDonante.buscar(idBuscado)).isNotNull();
    }
    @Test
    public void pudeBuscarUnDonantePorAtributo() {
        long documentoEsperado = 28456905;
        int cantidadDonantesCargados = 0, cantidadMaximaRegistros = 1;
        donantes = importadorDonantesUtil.importarDonantes(cantidadDonantesCargados, cantidadMaximaRegistros, pathArchivoDonantes);
        repositorioDonante.almacenar(donantes.getFirst());
        assertThat(repositorioDonante.buscar(donante -> donante.getIdentificador() == documentoEsperado)).isNotNull();
    }
    @Test
    public void actualizarUnDonanteNoAgregaAlRepositorio() {
        String nombreNuevo = "Diego Maradona";
        long identificadorEsperado = 28456905;
        Donante donanteCambiado = new DonanteBuilder().conNombre(nombreNuevo).conIdentificador(String.valueOf(identificadorEsperado)).build();
        int cantidadDonantesCargados = 0, cantidadMaximaRegistros = 1, donantesEsperados = 1;
        donantes = importadorDonantesUtil.importarDonantes(cantidadDonantesCargados, cantidadMaximaRegistros, pathArchivoDonantes);
        repositorioDonante.almacenar(donantes.getFirst());
        repositorioDonante.almacenar(donanteCambiado);
        assertThat(repositorioDonante.obtenerElementos().size()).isEqualTo(donantesEsperados);
    }
    @Test
    public void actualizarUnDonanteActualizaElValor() {
        String nombreNuevo = "Diego Maradona";
        long identificadorEsperado = 28456905;
        Donante donanteCambiado = new DonanteBuilder().conNombre(nombreNuevo).conIdentificador(String.valueOf(identificadorEsperado)).build();
        int cantidadDonantesCargados = 0, cantidadMaximaRegistros = 1;
        donantes = importadorDonantesUtil.importarDonantes(cantidadDonantesCargados, cantidadMaximaRegistros, pathArchivoDonantes);
        repositorioDonante.almacenar(donantes.getFirst());
        repositorioDonante.almacenar(donanteCambiado);
        assertThat(repositorioDonante.obtenerElementos().values().stream().findFirst().get().getNombre()).isEqualTo(nombreNuevo);
    }
    @Test
    public void elDonanteImportadoMasDeUnContacto() {
        int cantidadDonantesCargados = 0, cantidadMaximaRegistros = 1, cantidadEsperada = 2;
        donantes = importadorDonantesUtil.importarDonantes(cantidadDonantesCargados, cantidadMaximaRegistros, pathArchivoDonantes);
        repositorioDonante.almacenar(donantes.getFirst());
        assertThat(repositorioDonante.obtenerElementos().values().stream().findFirst().get().getContactos().size()).isEqualTo(cantidadEsperada);
    }
    @Test
    public void elDonanteImportadoTieneUnContactoPreferido() {
        int cantidadDonantesCargados = 0, cantidadMaximaRegistros = 1, cantidadEsperada = 1;
        donantes = importadorDonantesUtil.importarDonantes(cantidadDonantesCargados, cantidadMaximaRegistros, pathArchivoDonantes);
        repositorioDonante.almacenar(donantes.getFirst());
        assertThat(repositorioDonante.obtenerElementos().values().stream().findFirst().get().getContactosPreferidos().size()).isEqualTo(cantidadEsperada);
    }
    @Test
    public void elDonanteImportadoTieneContactoPreferidoMail() {
        int cantidadDonantesCargados = 0, cantidadMaximaRegistros = 1;
        donantes = importadorDonantesUtil.importarDonantes(cantidadDonantesCargados, cantidadMaximaRegistros, pathArchivoDonantes);
        repositorioDonante.almacenar(donantes.getFirst());
        assertThat(repositorioDonante.obtenerElementos().values().stream().findFirst().get().getContactosPreferidos().getFirst().getTipoContactoEnum()).isEqualTo(TipoContactoEnum.MAIL);
    }
    @Test
    public void elServicioAlmacenaMuchosDonantes() {
        int donantesEsperados = 4;
        servicioDonaciones.importarDonantes(pathArchivoDonantesReducido);
        assertThat(repositorioDonante.obtenerElementos().size()).isEqualTo(donantesEsperados);
    }
    @Test
    public void elServicioAlmacenaMuchosDonantesDosVecesNoPasaNada() {
        int donantesEsperados = 4;
        servicioDonaciones.importarDonantes(pathArchivoDonantesReducido);
        servicioDonaciones.importarDonantes(pathArchivoDonantesReducido);
        assertThat(repositorioDonante.obtenerElementos().size()).isEqualTo(donantesEsperados);
    }
    /*
    --> Stress tests <--
    Las pruebas las pasó, las comento para no estar tanto tiempo esperando

    @Test
    public void elServicioAlmacenaLosDonantesStress() {
        int donantesEsperados = 19999; // porque 1 es el header
        servicioDonaciones.importarDonantes(pathArchivoDonantes);
        assertThat(repositorioDonantes.obtenerElementos().size()).isEqualTo(donantesEsperados);
    }

    @Test
    public void elServicioImportaDosVecesNoPasaNadaStress() {
        int donantesEsperados = 19999; // porque 1 es el header
        servicioDonaciones.importarDonantes(pathArchivoDonantes);
        servicioDonaciones.importarDonantes(pathArchivoDonantes);
        assertThat(repositorioDonantes.obtenerElementos().size()).isEqualTo(donantesEsperados);
    }*/

}
