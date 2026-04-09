package Game;

import org.newdawn.slick.*;

public class Game extends BasicGame {

    private GameManager gm;

    public Game() {
        super("Test Slick2D");
    }

    @Override
    public void init(GameContainer gc) throws SlickException {
        gm = GameManager.getInstance();
        gm.setGame(this);
        gm.initGame(gc);
        
    }

    @Override
    public void update(GameContainer gc, int delta) throws SlickException {
        gm.update(gc, delta);
    }

    @Override
    public void render(GameContainer gc, Graphics g) throws SlickException {
        gm.render(gc, g);
    }
}
