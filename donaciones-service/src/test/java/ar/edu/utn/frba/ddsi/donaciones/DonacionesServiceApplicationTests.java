package ar.edu.utn.frba.ddsi.donaciones;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.contacto.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.donaciones.utils.ImportadorDonantesUtil;
import org.junit.jupiter.api.BeforeEach;
import ar.edu.utn.frba.ddsi.donaciones.controllers.TestController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.client.RestTestClient;

import static org.assertj.core.api.Assertions.assertThat;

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

    @BeforeEach
    void setUp(){
        donantes = new ArrayList<>();
    }


    private RestTestClient cliente;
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
}
