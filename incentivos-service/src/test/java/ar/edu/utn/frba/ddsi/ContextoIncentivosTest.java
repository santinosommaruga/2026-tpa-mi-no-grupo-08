package ar.edu.utn.frba.ddsi;

import ar.edu.utn.frba.ddsi.controllers.DonacionController;
import ar.edu.utn.frba.ddsi.controllers.InsigniaController;
import ar.edu.utn.frba.ddsi.controllers.MisionController;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class ContextoIncentivosTest {
    /*
    @Autowired
    private MisionController misionController;
    @Autowired
    private InsigniaController insigniaController;
    @Autowired
    private DonacionController donacionController;

    @Test
    @DisplayName("el contexto de Spring levanta y los controllers quedan cableados con sus services")
    void contextoLevantaConControllers() {
        assertNotNull(misionController);
        assertNotNull(insigniaController);
        assertNotNull(donacionController);
    }

     */
}
