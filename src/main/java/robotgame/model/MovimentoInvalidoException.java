package robotgame.model;

public class MovimentoInvalidoException extends Exception {

    public MovimentoInvalidoException(String movimento) {
        super("Movimento inválido: " + traduzirMovimento(movimento));
    }

    private static String traduzirMovimento(String movimento) {
        if (movimento == null) {
            return "desconhecido";
        }

        return switch (movimento.trim().toLowerCase()) {
            case "up" -> "cima";
            case "down" -> "baixo";
            case "left" -> "esquerda";
            case "right" -> "direita";
            default -> movimento;
        };
    }
}
