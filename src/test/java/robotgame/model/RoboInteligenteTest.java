package robotgame.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RoboInteligenteTest {

    @Test
    void deveEscolherOutroMovimentoQuandoOPrimeiroForInvalido() throws MovimentoInvalidoException {
        RoboInteligente robo = new RoboInteligente("Verde");

        robo.mover("left");

        assertTrue(robo.getX() >= 0 && robo.getY() >= 0);
        assertNotEquals(0, robo.getX() + robo.getY());
        assertNotEquals("left", robo.getUltimoMovimentoRealizado());
    }

    @Test
    void deveLancarExcecaoQuandoTodosOsMovimentosForemInvalidos() {
        RoboInteligente robo = new RoboInteligente("Verde", 4);
        robo.setPosicao(-1, -1);

        assertThrows(MovimentoInvalidoException.class, () -> robo.mover("left"));
    }

    @Test
    void deveExibirMensagemEmPortuguesQuandoMovimentoForInvalido() {
        MovimentoInvalidoException exception = new MovimentoInvalidoException("up");

        assertEquals("Movimento inválido: cima", exception.getMessage());
    }
}
