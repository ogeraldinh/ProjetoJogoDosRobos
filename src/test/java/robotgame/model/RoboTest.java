package robotgame.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RoboTest {

    @Test
    void deveAceitarOsTamanhosMinimoEMaximoDoTabuleiro() {
        assertEquals(4, new Robo("Azul", 4).getTamanhoTabuleiro());
        assertEquals(10, new Robo("Azul", 10).getTamanhoTabuleiro());
    }

    @Test
    void deveRejeitarTamanhosForaDoIntervaloPermitido() {
        assertThrows(IllegalArgumentException.class, () -> new Robo("Azul", 3));
        assertThrows(IllegalArgumentException.class, () -> new Robo("Azul", 11));
    }
}