package robotgame.model;

public class Rocha extends Obstaculo {

    public Rocha(int id, int x, int y) {
        super(id, x, y);
    }

    @Override
    public void bater(Robo robo) {
        if (robo != null && robo.isAtivo()) {
            robo.voltarParaUltimaPosicao();
        }
    }
}
