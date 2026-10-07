package robotgame.model;

public class Bomba extends Obstaculo {

    public Bomba(int id, int x, int y) {
        super(id, x, y);
    }

    @Override
    public void bater(Robo robo) {
        if (robo != null && robo.isAtivo()) {
            robo.explodir();
            desativar();
        }
    }
}
