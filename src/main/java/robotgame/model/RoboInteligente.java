package robotgame.model;

public class RoboInteligente extends Robo {

    private static final String[] MOVIMENTOS = {
            "up", "right", "down", "left"
    };

    private String ultimoMovimentoInvalido;
    private String ultimoMovimentoRealizado;

    public RoboInteligente(String cor) {
        super(cor);
    }

    public RoboInteligente(String cor, int tamanhoTabuleiro) {
        super(cor, tamanhoTabuleiro);
    }

    @Override
    public void mover(String movimento) throws MovimentoInvalidoException {
        String tentativa = normalizar(movimento);

        // Se o movimento é válido e não repete o último inválido,
        // o robô faz o movimento normalmente.
        if (podeMover(tentativa)
                && !tentativa.equals(ultimoMovimentoInvalido)) {

            realizar(tentativa);
            ultimoMovimentoInvalido = null;
            return;
        }

        // O movimento escolhido foi inválido.
        ultimoMovimentoInvalido = tentativa;

        // Procura outro movimento válido.
        for (String alternativa : MOVIMENTOS) {

            if (!alternativa.equals(tentativa)
                    && !alternativa.equals(ultimoMovimentoInvalido)
                    && podeMover(alternativa)) {

                realizar(alternativa);
                ultimoMovimentoInvalido = null;
                return;
            }
        }

        // Não encontrou nenhum movimento possível.
        throw new MovimentoInvalidoException(movimento);
    }

    private void realizar(String movimento)
            throws MovimentoInvalidoException {

        super.mover(movimento);
        ultimoMovimentoRealizado = movimento;
    }

    private boolean podeMover(String movimento) {
        int novoX = getX();
        int novoY = getY();

        switch (movimento) {
            case "up" -> novoY++;
            case "down" -> novoY--;
            case "right" -> novoX++;
            case "left" -> novoX--;
            default -> {
                return false;
            }
        }

        return novoX >= 0
                && novoY >= 0
                && novoX < getTamanhoTabuleiro()
                && novoY < getTamanhoTabuleiro();
    }

    public String getUltimoMovimentoRealizado() {
        return ultimoMovimentoRealizado;
    }
}