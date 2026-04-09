package Game;

import org.newdawn.slick.Color;
import org.newdawn.slick.Graphics;

public class FloatingDamage {
    private float x, y;
    private String text;
    private Color color;
    private float alpha = 1.0f;
    private float speedY = 0.05f;
    private int lifetime = 1000;
    private int age = 0;

    public FloatingDamage(float x, float y, int damage) {
        this.x = x;
        this.y = y;
        this.text = String.valueOf(damage);
        this.color = Color.red;
    }
    
    public FloatingDamage(float x, float y, int damage, Color color) {
        this.x = x;
        this.y = y;
        this.text = String.valueOf(damage);
        this.color = color;
    }

    public boolean update(int delta) {
        age += delta;
        y -= speedY * delta;
        alpha = Math.max(0, 1.0f - (float) age / lifetime);
        return age >= lifetime;
    }

    public void render(Graphics g) {
        g.setColor(new Color(color.r, color.g, color.b, alpha));
        g.drawString(text, x, y);
    }
}
