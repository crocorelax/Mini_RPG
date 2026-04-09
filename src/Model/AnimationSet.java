package Model;

import org.newdawn.slick.Animation;
import org.newdawn.slick.SpriteSheet;
import org.newdawn.slick.SlickException;

import java.util.HashMap;

public class AnimationSet {

    private HashMap<String, Animation[]> animations = new HashMap<>();
    private Animation current;
    private float scale = 1.0f;
    private int direction = 0;

    public void addAnimation(String name, String path, int frameWidth, int frameHeight,
                             int startX, int startY, int endX, int endY, int duration) throws SlickException {
        SpriteSheet sheet = new SpriteSheet(path, frameWidth, frameHeight);
        Animation anim = new Animation(sheet, startX, startY, endX, endY, true, duration, true);
        animations.put(name, new Animation[]{anim}); 
        if (current == null) current = anim;
    }

    public void addDirectionalAnimation(String name, String path, int frameWidth, int frameHeight,
                                        int framesPerRow, int rows, int duration) throws SlickException {
        SpriteSheet sheet = new SpriteSheet(path, frameWidth, frameHeight);
        Animation[] dirs = new Animation[rows];

        for (int row = 0; row < rows; row++) {
            dirs[row] = new Animation();
            for (int col = 0; col < framesPerRow; col++) {
                dirs[row].addFrame(sheet.getSprite(col, row), duration);
            }
        }

        animations.put(name, dirs);
        if (current == null) current = dirs[0];
    }

    public void setState(String name) {
        Animation[] anims = animations.get(name);
        if (anims != null) {
            if (anims.length > 1) current = anims[direction];
            else current = anims[0];
        }
    }

    public void setDirection(int dir) {
        this.direction = dir;
    }

    public void update(int delta) {
        if (current != null) current.update(delta);
    }

    public void render(String state, float x, float y) {
        setState(state);

        if (current != null) {
            float w = current.getWidth() * scale;
            float h = current.getHeight() * scale;

            float drawX = x - w / 2f;
            float drawY = y - h / 2f;
                
            current.draw(drawX, drawY, w, h);
        }
    }

    public void setScale(float scale) {
        this.scale = scale;
    }

	public int getDirection() {
		
		return direction;
	}
}
