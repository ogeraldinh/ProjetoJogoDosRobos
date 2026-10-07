package robotgame.controller;

import java.util.List;
import java.util.Random;

import robotgame.model.Bomba;
import robotgame.model.MovimentoInvalidoException;
import robotgame.model.Obstaculo;
import robotgame.model.Robo;
import robotgame.model.RoboInteligente;
import robotgame.model.Rocha;

public class SimulacaoAutomatica {

    public enum Tipo {
        DISPUTA,
        COMPARACAO,
        OBSTACULOS
    }

    public record Jogada(
            int indiceRobo,
            String nomeRobo,
            String movimento,
            int x,
            int y,
            boolean valida,
            String obstaculo) {
    }

    private static final String[] MOVIMENTOS = {
            "up", "down", "left", "right"
    };

    private final Tipo tipo;
    private final Robo robo1;
    private final Robo robo2;

    private final int alimentoX;
    private final int alimentoY;

    private final List<Obstaculo> obstaculos;
    private final Random aleatorio;

    private final int[] movimentosValidos = new int[2];
    private final int[] movimentosInvalidos = new int[2];

    private int proximoRobo;

    public SimulacaoAutomatica(
            Tipo tipo,
            Robo robo1,
            Robo robo2,
            int alimentoX,
            int alimentoY,
            List<Obstaculo> obstaculos) {

        this(
                tipo,
                robo1,
                robo2,
                alimentoX,
                alimentoY,
                obstaculos,
                new Random());
    }

    SimulacaoAutomatica(
            Tipo tipo,
            Robo robo1,
            Robo robo2,
            int alimentoX,
            int alimentoY,
            List<Obstaculo> obstaculos,
            Random aleatorio) {

        this.tipo = tipo;
        this.robo1 = robo1;
        this.robo2 = robo2;
        this.alimentoX = alimentoX;
        this.alimentoY = alimentoY;
        this.obstaculos = List.copyOf(obstaculos);
        this.aleatorio = aleatorio;
    }

    public Jogada executarProximaJogada() {

        if (isConcluida()) {
            return null;
        }

        int indice = proximoRobo;
        Robo robo = indice == 0 ? robo1 : robo2;

        proximoRobo = 1 - proximoRobo;

        // Robô que já terminou não precisa continuar jogando.
        if (!robo.isAtivo()
                || (tipo == Tipo.COMPARACAO
                        && robo.encontrouAlimento(alimentoX, alimentoY))) {

            return executarProximaJogada();
        }

        String movimento = MOVIMENTOS[aleatorio.nextInt(MOVIMENTOS.length)];

        boolean valido = false;
        String obstaculo = "";

        try {

            robo.mover(movimento);

            valido = true;
            movimentosValidos[indice]++;

            // O RoboInteligente pode ter escolhido outro movimento.
            if (robo instanceof RoboInteligente inteligente) {
                movimento = inteligente.getUltimoMovimentoRealizado();
            }

            if (tipo == Tipo.OBSTACULOS) {
                obstaculo = verificarObstaculo(robo);
            }

        } catch (MovimentoInvalidoException e) {

            movimentosInvalidos[indice]++;
        }

        return new Jogada(
                indice,
                robo.getCor(),
                movimento,
                robo.getX(),
                robo.getY(),
                valido,
                obstaculo);
    }

    private String verificarObstaculo(Robo robo) {

        for (Obstaculo obstaculo : obstaculos) {

            boolean mesmaPosicao = obstaculo.getX() == robo.getX()
                    && obstaculo.getY() == robo.getY();

            if (obstaculo.isAtivo() && mesmaPosicao) {

                obstaculo.bater(robo);

                if (obstaculo instanceof Bomba) {
                    return "bomba";
                }

                if (obstaculo instanceof Rocha) {
                    return "rocha";
                }
            }
        }

        return "";
    }

    public boolean isConcluida() {

        boolean encontrou1 = robo1.encontrouAlimento(alimentoX, alimentoY);

        boolean encontrou2 = robo2.encontrouAlimento(alimentoX, alimentoY);

        return switch (tipo) {

            case DISPUTA ->
                encontrou1 || encontrou2;

            case COMPARACAO ->
                encontrou1 && encontrou2;

            case OBSTACULOS ->
                encontrou1
                        || encontrou2
                        || (!robo1.isAtivo()
                                && !robo2.isAtivo());
        };
    }

    public boolean isAlimentoDisponivel() {

        boolean encontrou1 = robo1.encontrouAlimento(alimentoX, alimentoY);

        boolean encontrou2 = robo2.encontrouAlimento(alimentoX, alimentoY);

        if (tipo == Tipo.COMPARACAO) {
            return !(encontrou1 && encontrou2);
        }

        return !(encontrou1 || encontrou2);
    }

    public String criarResumo() {

        String resultado;

        if (tipo == Tipo.DISPUTA) {

            resultado = robo1.encontrouAlimento(alimentoX, alimentoY)
                    ? "O robô " + robo1.getCor()
                            + " venceu a disputa."
                    : "O robô " + robo2.getCor()
                            + " venceu a disputa.";

        } else if (tipo == Tipo.COMPARACAO) {

            resultado = "Os dois robôs encontraram o alimento.";

            if (movimentosValidos[0] < movimentosValidos[1]) {
                resultado += " O robô " + robo1.getCor()
                        + " precisou de menos movimentos válidos.";
            } else if (movimentosValidos[1] < movimentosValidos[0]) {
                resultado += " O robô " + robo2.getCor()
                        + " precisou de menos movimentos válidos.";
            } else {
                resultado += " Os dois usaram a mesma quantidade de movimentos válidos.";
            }

        } else if (robo1.encontrouAlimento(alimentoX, alimentoY)) {

            resultado = "O robô " + robo1.getCor()
                    + " encontrou o alimento.";

        } else if (robo2.encontrouAlimento(alimentoX, alimentoY)) {

            resultado = "O robô " + robo2.getCor()
                    + " encontrou o alimento.";

        } else {

            resultado = "Os dois robôs explodiram antes de encontrar o alimento.";
        }

        return resultado
                + "\n\n"
                + criarResumoRobo(robo1, 0)
                + "\n"
                + criarResumoRobo(robo2, 1);
    }

    private String criarResumoRobo(
            Robo robo,
            int indice) {

        String tipoRobo = robo instanceof RoboInteligente
                ? "inteligente"
                : "normal";

        return "Robô " + robo.getCor()
                + " (" + tipoRobo + "): "
                + movimentosValidos[indice]
                + " movimentos válidos e "
                + movimentosInvalidos[indice]
                + " inválidos.";
    }

    public String criarContadores() {
        String nivelRobo1 = robo1 instanceof RoboInteligente
                ? "inteligente"
                : "normal";

        String nivelRobo2 = robo2 instanceof RoboInteligente
                ? "inteligente"
                : "normal";

        return "Robô " + robo1.getCor()
                + " (" + nivelRobo1 + "): "
                + movimentosValidos[0]
                + " válidos, "
                + movimentosInvalidos[0]
                + " inválidos\n"

                + "Robô " + robo2.getCor()
                + " (" + nivelRobo2 + "): "
                + movimentosValidos[1]
                + " válidos, "
                + movimentosInvalidos[1]
                + " inválidos";
    }

    public Robo getRobo1() {
        return robo1;
    }

    public Robo getRobo2() {
        return robo2;
    }

    public int getAlimentoX() {
        return alimentoX;
    }

    public int getAlimentoY() {
        return alimentoY;
    }

    public List<Obstaculo> getObstaculos() {
        return obstaculos;
    }

    public int getMovimentosValidos(int indiceRobo) {
        return movimentosValidos[indiceRobo];
    }

    public int getMovimentosInvalidos(int indiceRobo) {
        return movimentosInvalidos[indiceRobo];
    }
}