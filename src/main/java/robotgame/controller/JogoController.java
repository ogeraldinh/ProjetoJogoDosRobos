package robotgame.controller;

import robotgame.model.MovimentoInvalidoException;
import robotgame.model.Robo;
import robotgame.view.TabuleiroView;

public class JogoController {

    private final Robo robo1;
    private final Robo robo2;

    private final int alimentoX;
    private final int alimentoY;

    private TabuleiroView view;
    private Runnable onVitoria;

    private int indiceRoboAtual;
    private boolean alimentoConsumido;

    public JogoController(Robo robo, int alimentoX, int alimentoY) {
        this(robo, null, alimentoX, alimentoY);
    }

    public JogoController(
            Robo robo1,
            Robo robo2,
            int alimentoX,
            int alimentoY) {

        this.robo1 = robo1;
        this.robo2 = robo2;
        this.alimentoX = alimentoX;
        this.alimentoY = alimentoY;
    }

    public boolean isModoDoisRobos() {
        return robo2 != null;
    }

    public Robo getRoboAtual() {
        if (!isModoDoisRobos()) {
            return robo1;
        }

        return indiceRoboAtual == 0 ? robo1 : robo2;
    }

    public String getNomeRoboAtual() {
        return getRoboAtual().getCor();
    }

    public void setView(TabuleiroView view) {
        this.view = view;
    }

    public void setOnVitoria(Runnable onVitoria) {
        this.onVitoria = onVitoria;
    }

    public void mover(String movimento) {

        Robo robo = getRoboAtual();
        
        if (robo.encontrouAlimento(alimentoX, alimentoY)) {
            view.mostrarMensagem("Jogo concluído. O robô já encontrou o alimento.");
            return;
        }

        if (!robo.isAtivo()) {
            trocarTurno();
            return;
        }

        try {
            robo.mover(movimento);

            view.registrarMovimento(
                    robo.getCor(),
                    movimento,
                    robo.getX(),
                    robo.getY());

            if (robo.encontrouAlimento(alimentoX, alimentoY)) {
                alimentoConsumido = true;

                atualizarTela();

                view.mostrarMensagem(
                        "O robô encontrou o alimento!");

                view.bloquearControles();

                if (onVitoria != null) {
                    onVitoria.run();
                }

                return;
            }

        } catch (MovimentoInvalidoException e) {

            view.registrarMovimentoInvalido(
                    robo.getCor(),
                    movimento,
                    robo.getX(),
                    robo.getY());

            view.mostrarMensagem(e.getMessage());
        }

        trocarTurno();
        atualizarTela();
    }

    private void trocarTurno() {
        if (isModoDoisRobos()) {
            indiceRoboAtual = 1 - indiceRoboAtual;
        }
    }

    public void atualizarTela() {

        if (view == null) {
            return;
        }

        if (isModoDoisRobos()) {

            view.atualizarTabuleiro(
                    robo1,
                    robo2,
                    alimentoX,
                    alimentoY,
                    !alimentoConsumido,
                    getNomeRoboAtual());

            view.atualizarPosicao(
                    robo1.getX(),
                    robo1.getY(),
                    robo2.getX(),
                    robo2.getY());

        } else {

            view.atualizarTabuleiro(
                    robo1,
                    alimentoX,
                    alimentoY,
                    !alimentoConsumido);

            view.atualizarPosicao(
                    robo1.getX(),
                    robo1.getY());

            view.setTurnoAtual(
                    "Vez do robô: " + robo1.getCor());
        }
    }
}