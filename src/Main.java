import org.newdawn.slick.AppGameContainer;
import org.newdawn.slick.SlickException;

import Game.Game;

public class Main {

	public static void main(String[] args) {
		
		try {
            AppGameContainer app = new AppGameContainer(new Game());
            app.setDisplayMode(1200, 1000, false);
            app.start();
        } catch (SlickException e) {
            e.printStackTrace();
        }
	}

}
