package ar.edu.utn.frba.ddsi;

import ar.edu.utn.frba.ddsi.controllers.DonacionController;
import ar.edu.utn.frba.ddsi.controllers.InsigniaController;
import ar.edu.utn.frba.ddsi.controllers.MisionController;
import ar.edu.utn.frba.ddsi.dtos.InsigniaDTO;
import ar.edu.utn.frba.ddsi.models.entities.Categoria.Colaborador;
import ar.edu.utn.frba.ddsi.models.entities.Categoria.EstadoCategoria;
import ar.edu.utn.frba.ddsi.models.entities.Categoria.Sostenedor;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.Bien.Bien;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.Categoria.CategoriaBien;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.Categoria.SubcategoriaBien;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.Donacion;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.EstadoDonacion;
import ar.edu.utn.frba.ddsi.models.entities.Donacion.ItemDonacion.ItemDonacion;
import ar.edu.utn.frba.ddsi.models.entities.Donante.Donante;
import ar.edu.utn.frba.ddsi.models.entities.Insignia.Insignia;
import ar.edu.utn.frba.ddsi.models.entities.Mision.EstadoMision;
import ar.edu.utn.frba.ddsi.models.entities.Mision.Mision;
import ar.edu.utn.frba.ddsi.models.entities.Mision.TipoMision.HabilDonador;
import ar.edu.utn.frba.ddsi.repositories.CategoriaRepository;
import ar.edu.utn.frba.ddsi.repositories.DonanteRepository;
import ar.edu.utn.frba.ddsi.repositories.InsigniaRepository;
import ar.edu.utn.frba.ddsi.repositories.MisionRepository;
import ar.edu.utn.frba.ddsi.services.DonacionService;
import ar.edu.utn.frba.ddsi.services.InsigniaService;
import ar.edu.utn.frba.ddsi.services.MisionService;
import ar.edu.utn.frba.ddsi.services.impl.DonacionServiceImpl;
import ar.edu.utn.frba.ddsi.services.impl.InsigniaServiceImpl;
import ar.edu.utn.frba.ddsi.services.impl.MisionServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

class CapasIncentivosTest {

    private HabilDonador misionHabilDonador(int objetivo, EstadoMision estado) {
        HabilDonador mision = new HabilDonador();
        mision.setCantidadBienesNecesaria(objetivo);
        mision.setEstado(estado);
        return mision;
    }

    private Donacion donacionDe(int cantidadBienes) {
        CategoriaBien categoria = new CategoriaBien();
        categoria.setNombre("Ropa");
        SubcategoriaBien sub = new SubcategoriaBien();
        sub.setCategoria(categoria);
        Bien bien = new Bien();
        bien.setSubcategoria(sub);
        ItemDonacion item = new ItemDonacion();
        item.setBien(bien);
        item.setCantidad((long) cantidadBienes);

        Donacion donacion = new Donacion();
        donacion.setFecha(LocalDate.now());
        donacion.setEstado(EstadoDonacion.ENTREGADA);
        donacion.setItemsDonacion(new ArrayList<>(List.of(item)));
        return donacion;
    }

    private Donante donanteCon(Colaborador categoria, Donacion... donaciones) {
        Donante donante = new Donante();
        donante.setId(1L);
        donante.setCategorias(new ArrayList<>(List.of(categoria)));
        donante.setDonaciones(new ArrayList<>(Arrays.asList(donaciones)));
        return donante;
    }

    @Nested
    @DisplayName("DonacionServiceImpl: recalculo de progreso ante una donacion")
    class DonacionServiceTest {

        @Test
        @DisplayName("una donacion que completa la mision actual la marca COMPLETADA, publica la insignia y persiste el donante")
        void completaMisionActualYGuarda() {
            DonanteRepository donanteRepository = mock(DonanteRepository.class);
            InsigniaService insigniaService = mock(InsigniaService.class);
            DonacionServiceImpl service = new DonacionServiceImpl(donanteRepository, insigniaService);

            HabilDonador mision = misionHabilDonador(5, EstadoMision.EN_CURSO);
            Colaborador colaborador = new Colaborador(EstadoCategoria.ACTUAL);
            colaborador.setMisiones(new ArrayList<>(List.of(mision)));
            Donante donante = donanteCon(colaborador, donacionDe(5));

            when(donanteRepository.findById(1L)).thenReturn(donante);

            service.chequearEstadoMisionYCategoria(1L);

            assertEquals(EstadoMision.COMPLETADA, mision.getEstado());
            verify(insigniaService).publicarInsignia(any());
            verify(donanteRepository).save(donante);
        }

        @Test
        @DisplayName("al completar todas las misiones de la categoria el donante sube a la siguiente")
        void completarCategoriaPromueveDeCategoria() {
            DonanteRepository donanteRepository = mock(DonanteRepository.class);
            InsigniaService insigniaService = mock(InsigniaService.class);
            DonacionServiceImpl service = new DonacionServiceImpl(donanteRepository, insigniaService);

            HabilDonador mision = misionHabilDonador(5, EstadoMision.EN_CURSO);
            Colaborador colaborador = new Colaborador(EstadoCategoria.ACTUAL);
            colaborador.setMisiones(new ArrayList<>(List.of(mision)));
            Donante donante = donanteCon(colaborador, donacionDe(5));

            when(donanteRepository.findById(1L)).thenReturn(donante);

            service.chequearEstadoMisionYCategoria(1L);

            assertEquals(2, donante.getCategorias().size());
            assertInstanceOf(Sostenedor.class, donante.getCategorias().get(1));
        }

        @Test
        @DisplayName("una donacion insuficiente deja la mision EN_CURSO y no promueve")
        void donacionInsuficienteNoCompleta() {
            DonanteRepository donanteRepository = mock(DonanteRepository.class);
            InsigniaService insigniaService = mock(InsigniaService.class);
            DonacionServiceImpl service = new DonacionServiceImpl(donanteRepository, insigniaService);

            HabilDonador mision = misionHabilDonador(10, EstadoMision.EN_CURSO);
            Colaborador colaborador = new Colaborador(EstadoCategoria.ACTUAL);
            colaborador.setMisiones(new ArrayList<>(List.of(mision)));
            Donante donante = donanteCon(colaborador, donacionDe(4));

            when(donanteRepository.findById(1L)).thenReturn(donante);

            service.chequearEstadoMisionYCategoria(1L);

            assertEquals(EstadoMision.EN_CURSO, mision.getEstado());
            assertEquals(1, donante.getCategorias().size());
            verify(insigniaService, never()).publicarInsignia(any());
        }

        @Test
        @DisplayName("al completar la mision actual se desbloquea la siguiente de la categoria")
        void completarMisionDesbloqueaLaSiguiente() {
            DonanteRepository donanteRepository = mock(DonanteRepository.class);
            InsigniaService insigniaService = mock(InsigniaService.class);
            DonacionServiceImpl service = new DonacionServiceImpl(donanteRepository, insigniaService);

            HabilDonador primera = misionHabilDonador(5, EstadoMision.EN_CURSO);
            HabilDonador segunda = misionHabilDonador(50, EstadoMision.SIN_EMPEZAR);
            Colaborador colaborador = new Colaborador(EstadoCategoria.ACTUAL);
            colaborador.setMisiones(new ArrayList<>(List.of(primera, segunda)));
            Donante donante = donanteCon(colaborador, donacionDe(5));

            when(donanteRepository.findById(1L)).thenReturn(donante);

            service.chequearEstadoMisionYCategoria(1L);

            assertEquals(EstadoMision.COMPLETADA, primera.getEstado());
            assertEquals(EstadoMision.EN_CURSO, segunda.getEstado());
            assertEquals(1, donante.getCategorias().size());
        }
    }

    @Nested
    @DisplayName("MisionServiceImpl: misiones completadas de un donante")
    class MisionServiceTest {

        @Test
        @DisplayName("devuelve solo las misiones en estado COMPLETADA")
        void devuelveSoloCompletadas() {
            DonanteRepository donanteRepository = mock(DonanteRepository.class);
            MisionRepository misionRepository = mock(MisionRepository.class);
            CategoriaRepository categoriaRepository = mock(CategoriaRepository.class);
            MisionServiceImpl service = new MisionServiceImpl(misionRepository, donanteRepository, categoriaRepository);

            Mision completada = misionHabilDonador(5, EstadoMision.COMPLETADA);
            Mision enCurso = misionHabilDonador(5, EstadoMision.EN_CURSO);
            Colaborador colaborador = new Colaborador(EstadoCategoria.ACTUAL);
            colaborador.setMisiones(new ArrayList<>(List.of(completada, enCurso)));
            Donante donante = donanteCon(colaborador);

            when(donanteRepository.buscarDonante(1L)).thenReturn(donante);

            List<Mision> resultado = service.buscarMisionesCompletadas(1L);

            assertEquals(1, resultado.size());
            assertSame(completada, resultado.get(0));
        }
    }

    @Nested
    @DisplayName("InsigniaServiceImpl: insignias obtenidas de un donante")
    class InsigniaServiceTest {

        @Test
        @DisplayName("devuelve las insignias de las misiones completadas")
        void devuelveInsigniasDeMisionesCompletadas() {
            InsigniaRepository insigniaRepository = mock(InsigniaRepository.class);
            MisionRepository misionRepository = mock(MisionRepository.class);
            DonanteRepository donanteRepository = mock(DonanteRepository.class);
            CategoriaRepository categoriaRepository = mock(CategoriaRepository.class);
            InsigniaServiceImpl service = new InsigniaServiceImpl(
                    insigniaRepository, misionRepository, donanteRepository, categoriaRepository);

            Insignia insigniaObtenida = new Insignia();
            insigniaObtenida.setId(99L);
            Mision completada = misionHabilDonador(5, EstadoMision.COMPLETADA);
            completada.setInsignia(insigniaObtenida);
            Mision enCurso = misionHabilDonador(5, EstadoMision.EN_CURSO);
            enCurso.setInsignia(new Insignia());

            Colaborador colaborador = new Colaborador(EstadoCategoria.ACTUAL);
            colaborador.setMisiones(new ArrayList<>(List.of(completada, enCurso)));
            Donante donante = donanteCon(colaborador);

            when(donanteRepository.findById(1L)).thenReturn(donante);

            List<Insignia> resultado = service.buscarInsigniasObtenidas(1L);

            assertEquals(1, resultado.size());
            assertSame(insigniaObtenida, resultado.get(0));
        }

        @Test
        @DisplayName("toDTO mapea id, imagen y texto descriptivo de la insignia")
        void toDTOMapeaCampos() {
            InsigniaServiceImpl service = new InsigniaServiceImpl(
                    mock(InsigniaRepository.class), mock(MisionRepository.class),
                    mock(DonanteRepository.class), mock(CategoriaRepository.class));
            Insignia insignia = new Insignia();
            insignia.setId(5L);
            insignia.setImagen("insignia.png");
            insignia.setTextoDescriptivo("Primer hito alcanzado");

            InsigniaDTO dto = service.toDTO(insignia);

            assertEquals(5L, dto.id());
            assertEquals("insignia.png", dto.imagen());
            assertEquals("Primer hito alcanzado", dto.textoDescriptivo());
        }
    }

    @Nested
    @DisplayName("MisionController")
    class MisionControllerTest {

        @Test
        @DisplayName("GET /misiones/{id} responde 200 y delega en el service")
        void getMisionesCompletadas() throws Exception {
            MisionService service = mock(MisionService.class);
            when(service.buscarMisionesCompletadas(1L))
                    .thenReturn(List.of(misionHabilDonador(5, EstadoMision.COMPLETADA)));
            MockMvc mvc = standaloneSetup(new MisionController(service)).build();

            mvc.perform(get("/incentivos-service/misiones/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(1));

            verify(service).buscarMisionesCompletadas(1L);
        }
    }

    @Nested
    @DisplayName("InsigniaController")
    class InsigniaControllerTest {

        @Test
        @DisplayName("GET /insignias/{id} responde 200 y delega en el service")
        void getInsigniasObtenidas() throws Exception {
            InsigniaService service = mock(InsigniaService.class);
            Insignia insignia = new Insignia();
            insignia.setId(7L);
            when(service.buscarInsigniasObtenidas(1L)).thenReturn(List.of(insignia));
            MockMvc mvc = standaloneSetup(new InsigniaController(service)).build();

            mvc.perform(get("/incentivos-service/insignias/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(1));

            verify(service).buscarInsigniasObtenidas(1L);
        }
    }

    @Nested
    @DisplayName("DonacionController")
    class DonacionControllerTest {

        @Test
        @DisplayName("POST /donaciones/{id_donante} responde 200 y dispara el recalculo")
        void postIngestaDonacion() throws Exception {
            DonacionService service = mock(DonacionService.class);
            MockMvc mvc = standaloneSetup(new DonacionController(service)).build();

            mvc.perform(post("/incentivos-service/donaciones/1"))
                    .andExpect(status().isOk());

            verify(service).chequearEstadoMisionYCategoria(1L);
        }
    }
}
