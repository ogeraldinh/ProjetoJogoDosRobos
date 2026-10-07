package robotgame.model;

public abstract class Obstaculo {
    private final int id;
    private final int x;
    private final int y;
    private boolean ativo = true;

    protected Obstaculo(int id, int x, int y) {
        this.id = id;
        this.x = x;
        this.y = y;
    }

    public int getId() {
        return id;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void desativar() {
        ativo = false;
    }

    public abstract void bater(Robo robo);
}
