package robotgame.model;

public class Robo {
    public static final int TAMANHO_MINIMO_TABULEIRO = 4;
    public static final int TAMANHO_MAXIMO_TABULEIRO = 10;

    private int x;
    private int y;
    private int ultimaX;
    private int ultimaY;
    private boolean ativo = true;

    private final String cor;
    private final int tamanhoTabuleiro;

    public Robo(String cor) {
        this(cor, TAMANHO_MINIMO_TABULEIRO);
    }

    public Robo(String cor, int tamanhoTabuleiro) {
        if (tamanhoTabuleiro < TAMANHO_MINIMO_TABULEIRO
                || tamanhoTabuleiro > TAMANHO_MAXIMO_TABULEIRO) {
            throw new IllegalArgumentException(
                    "O tamanho do tabuleiro deve estar entre 4 e 10.");
        }

        this.cor = cor;
        this.tamanhoTabuleiro = tamanhoTabuleiro;

        x = 0;
        y = 0;
        ultimaX = 0;
        ultimaY = 0;
    }

    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }

    public void setPosicao(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public String getCor() {
        return cor;
    }

    public int getTamanhoTabuleiro() {
        return tamanhoTabuleiro;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void explodir() {
        ativo = false;
    }

    public void voltarParaUltimaPosicao() {
        x = ultimaX;
        y = ultimaY;
    }

    public void mover(String movimento) throws MovimentoInvalidoException {
        if (!ativo) {
            throw new MovimentoInvalidoException(movimento);
        }

        int novoX = x;
        int novoY = y;

        switch (normalizar(movimento)) {
            case "up" -> novoY++;
            case "down" -> novoY--;
            case "right" -> novoX++;
            case "left" -> novoX--;
            default -> throw new MovimentoInvalidoException(movimento);
        }

        if (novoX < 0 || novoY < 0
                || novoX >= tamanhoTabuleiro
                || novoY >= tamanhoTabuleiro) {
            throw new MovimentoInvalidoException(movimento);
        }

        // Guarda a posição anterior para o caso de bater em uma rocha.
        ultimaX = x;
        ultimaY = y;

        x = novoX;
        y = novoY;
    }

    public void mover(int movimento) throws MovimentoInvalidoException {
        switch (movimento) {
            case 1 -> mover("up");
            case 2 -> mover("down");
            case 3 -> mover("right");
            case 4 -> mover("left");
            default -> throw new MovimentoInvalidoException(
                    String.valueOf(movimento));
        }
    }

    public boolean encontrouAlimento(int alimentoX, int alimentoY) {
        return x == alimentoX && y == alimentoY;
    }

    protected String normalizar(String movimento) {
        return movimento == null
                ? ""
                : movimento.trim().toLowerCase();
    }
}