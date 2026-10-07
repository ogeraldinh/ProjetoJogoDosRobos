package robotgame;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RoboApplicationTest {

    @Test
    void deveCalcularUmQuartoDaAreaDoTabuleiro() {
        assertEquals(4, RoboApplication.calcularQuantidadePadraoObstaculos(4));
        assertEquals(9, RoboApplication.calcularQuantidadePadraoObstaculos(6));
        assertEquals(6, RoboApplication.calcularQuantidadePadraoObstaculos(5));
    }

    @Test
    void devePosicionarAlimentoNoCentroDoTabuleiro() {
        assertEquals(2, RoboApplication.calcularPosicaoPadraoX(4));
        assertEquals(2, RoboApplication.calcularPosicaoPadraoY(4));
        assertEquals(5, RoboApplication.calcularPosicaoPadraoX(10));
        assertEquals(5, RoboApplication.calcularPosicaoPadraoY(10));
    }
}