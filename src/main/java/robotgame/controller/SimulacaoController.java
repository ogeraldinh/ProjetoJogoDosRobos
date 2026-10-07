package robotgame.controller;

import java.util.function.Consumer;

import javafx.application.Platform;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;
import robotgame.view.TabuleiroView;

public class SimulacaoController {
    private final SimulacaoAutomatica simulacao;
    private final TabuleiroView view;
    private final Consumer<String> aoConcluir;
    private final Timeline linhaDoTempo;
    private boolean encerrada;

    public SimulacaoController(SimulacaoAutomatica simulacao, TabuleiroView view, Consumer<String> aoConcluir,
            double velocidade) {
        this.simulacao = simulacao;
        this.view = view;
        this.aoConcluir = aoConcluir;
        linhaDoTempo = new Timeline(new KeyFrame(Duration.millis(400), event -> executarJogada()));
        linhaDoTempo.setRate(velocidade);
        linhaDoTempo.setCycleCount(Timeline.INDEFINITE);
    }

    public void iniciar() {
        atualizarTabuleiro();
        if (simulacao.isConcluida()) {
            concluir();
        } else {
            linhaDoTempo.play();
        }
    }

    public void parar() {
        encerrada = true;
        linhaDoTempo.stop();
    }

    private void executarJogada() {
        if (encerrada) {
            return;
        }

        SimulacaoAutomatica.Jogada jogada = simulacao.executarProximaJogada();
        if (jogada == null) {
            concluir();
            return;
        }

        if (jogada.valida()) {
            view.registrarMovimento(jogada.nomeRobo(), jogada.movimento(), jogada.x(), jogada.y());
        } else {
            view.registrarMovimentoInvalido(jogada.nomeRobo(), jogada.movimento(), jogada.x(), jogada.y());
        }

        atualizarTabuleiro();
        view.atualizarContadoresSimulacao(simulacao.criarContadores());

        if (jogada.obstaculo().equals("bomba")) {
            view.mostrarMensagem("O robô " + jogada.nomeRobo() + " atingiu uma bomba.");
        } else if (jogada.obstaculo().equals("rocha")) {
            view.mostrarMensagem("O robô " + jogada.nomeRobo() + " atingiu uma rocha e voltou à posição anterior.");
        }

        if (simulacao.isConcluida()) {
            concluir();
        }
    }

    private void atualizarTabuleiro() {
        view.atualizarTabuleiro(simulacao.getRobo1(), simulacao.getRobo2(), simulacao.getAlimentoX(),
                simulacao.getAlimentoY(), simulacao.isAlimentoDisponivel(), "Simulação automática",
                simulacao.getObstaculos());
        view.atualizarPosicao(simulacao.getRobo1().getX(), simulacao.getRobo1().getY(),
                simulacao.getRobo2().getX(), simulacao.getRobo2().getY());
    }

    private void concluir() {
        if (encerrada) {
            return;
        }

        encerrada = true;
        linhaDoTempo.stop();

        view.setTurnoAtual("Simulação concluída");
        view.bloquearControles();

        String resumo = simulacao.criarResumo();

        Platform.runLater(() -> {
            aoConcluir.accept(resumo);
        });
    }
}