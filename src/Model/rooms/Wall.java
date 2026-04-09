package Model.rooms;

import org.newdawn.slick.Color;
import org.newdawn.slick.Graphics;
import org.newdawn.slick.Image;

public class Wall {
    private float x, y, width, height;
    private Image sprite; 
    private Color color;
    
    private static boolean debugMode = true;


    public Wall(float x, float y, float width, float height, Color color) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.color = color;
        this.sprite = null;
    }
    
    public Wall(float x, float y, float width, float height, Image sprite) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.sprite = sprite;
        this.color = Color.pink;
    }

    public boolean collides(float px, float py, float entityWidth, float entityHeight) {
        return px < x + width && px + entityWidth > x &&
               py < y + height && py + entityHeight > y;
    }

    public float getX() { return x; }
    public float getY() { return y; }
    public float getWidth() { return width; }
    public float getHeight() { return height; }

    public void setX(float x) { this.x = x; }
    public void setY(float y) { this.y = y; }
    public void setWidth(float width) { this.width = width; }
    public void setHeight(float height) { this.height = height; }
    
    public void render(Graphics g) {
        if (sprite != null) {
            sprite.draw(x, y, width, height); 
        } else if (color != null && color != Color.transparent) {
            g.setColor(color);
            if(debugMode) g.setColor(Color.red);
            g.fillRect(x, y, width, height); 
        }
    }
}
