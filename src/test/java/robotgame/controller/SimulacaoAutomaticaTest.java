package robotgame.controller;

import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;

import robotgame.model.Bomba;
import robotgame.model.Robo;
import robotgame.model.RoboInteligente;
import robotgame.model.Rocha;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SimulacaoAutomaticaTest {

    @Test
    void deveAlternarRobosERegistrarMovimentoRealDoInteligente() {
        Robo normal = new Robo("Azul", 4);
        RoboInteligente inteligente = new RoboInteligente("Verde", 4);
        SimulacaoAutomatica simulacao = new SimulacaoAutomatica(SimulacaoAutomatica.Tipo.COMPARACAO, normal,
                inteligente, 3, 3, List.of(), randomComDirecao(2));

        SimulacaoAutomatica.Jogada jogadaNormal = simulacao.executarProximaJogada();
        SimulacaoAutomatica.Jogada jogadaInteligente = simulacao.executarProximaJogada();

        assertFalse(jogadaNormal.valida());
        assertEquals(0, jogadaNormal.indiceRobo());
        assertEquals(1, jogadaInteligente.indiceRobo());
        assertTrue(jogadaInteligente.valida());
        assertEquals("up", jogadaInteligente.movimento());
        assertEquals(1, simulacao.getMovimentosInvalidos(0));
        assertEquals(1, simulacao.getMovimentosValidos(1));
    }

    @Test
    void comparacaoSoTerminaQuandoAmbosEncontramOAlimento() {
        Robo normal = new Robo("Azul", 4);
        RoboInteligente inteligente = new RoboInteligente("Verde", 4);
        SimulacaoAutomatica simulacao = new SimulacaoAutomatica(SimulacaoAutomatica.Tipo.COMPARACAO, normal,
                inteligente, 2, 2, List.of());
        normal.setPosicao(2, 2);

        assertFalse(simulacao.isConcluida());
        assertTrue(simulacao.isAlimentoDisponivel());

        inteligente.setPosicao(2, 2);

        assertTrue(simulacao.isConcluida());
        assertFalse(simulacao.isAlimentoDisponivel());
    }

    @Test
    void rochaDevolveORoboEABombaExplodeEDesaparece() {
        Robo normal = new Robo("Azul", 4);
        RoboInteligente inteligente = new RoboInteligente("Verde", 4);
        Rocha rocha = new Rocha(1, 1, 0);
        SimulacaoAutomatica comRocha = new SimulacaoAutomatica(SimulacaoAutomatica.Tipo.OBSTACULOS, normal,
                inteligente, 3, 3, List.of(rocha), randomComDirecao(3));

        SimulacaoAutomatica.Jogada jogadaNaRocha = comRocha.executarProximaJogada();

        assertEquals("rocha", jogadaNaRocha.obstaculo());
        assertEquals(0, jogadaNaRocha.x());
        assertEquals(0, jogadaNaRocha.y());

        Robo roboComBomba = new Robo("Amarelo", 4);
        Robo outroRobo = new Robo("Roxo", 4);
        Bomba bomba = new Bomba(2, 1, 0);
        SimulacaoAutomatica comBomba = new SimulacaoAutomatica(SimulacaoAutomatica.Tipo.OBSTACULOS,
                roboComBomba, outroRobo, 3, 3, List.of(bomba), randomComDirecao(3));

        SimulacaoAutomatica.Jogada jogadaNaBomba = comBomba.executarProximaJogada();

        assertEquals("bomba", jogadaNaBomba.obstaculo());
        assertFalse(roboComBomba.isAtivo());
        assertFalse(bomba.isAtivo());
        assertFalse(comBomba.isConcluida());
    }

    private Random randomComDirecao(int indice) {
        return new Random() {
            @Override
            public int nextInt(int limite) {
                return indice % limite;
            }
        };
    }
}