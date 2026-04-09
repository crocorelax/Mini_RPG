package Game;

import org.newdawn.slick.Graphics;

//Interface pour tout ce qui peut être rendu
	public interface RenderableObject {
	    void render(Graphics g);
	    float getRenderY(); // pour le tri
	}