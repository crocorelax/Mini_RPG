	package Model.rooms;
	
	import org.newdawn.slick.Color;
	import org.newdawn.slick.Graphics;
	import org.newdawn.slick.Image;

import Game.RenderableObject;
	
	public class Decoration implements RenderableObject{
	    private float x, y;
	    private float width, height;
	    private Image sprite;
	    private Color color;
	    
	    private static boolean debugMode = false;

	
	    public Decoration(float x, float y, float width, float height, Image sprite) {
	        this.x = x;
	        this.y = y;
	        this.width = width;
	        this.height = height;
	        this.sprite = sprite;
	        this.color = Color.pink;
	    }
	
	    public Decoration(float x, float y, float width, float height, org.newdawn.slick.Color color) {
	        this.x = x;
	        this.y = y;
	        this.width = width;
	        this.height = height;
	        this.sprite = null;
	        this.color = color; 
	    }
	
	    public void render(Graphics g) {
	    	float drawX = x;
	        float drawY = y;

	        if (sprite != null) {
	            sprite.draw(drawX, drawY, width, height);
	        } else if (color != null) {
	            g.setColor(color);
	            g.fillOval(drawX, drawY, width, height);
	        }

	        
	        if (debugMode) {
	            g.setColor(Color.red);
	            g.drawRect(drawX, drawY, width, height);

	            g.setColor(new Color(180, 0, 255));
	            g.fillRect(x - 1, y - 1, 2, 2);
	        }
	    }
	
		public float getX() {
			return x;
		}
	
		public float getY() {
			return y;
		}
	
		public float getWidth() {
			return width;
		}
	
		public float getHeight() {
			return height;
		}
	
		public Image getSprite() {
			return sprite;
		}
	
		public Color getColor() {
			return color;
		}

		@Override
		public float getRenderY() {
			
			return y + height * 0.9f;
		}
	    
	    
	}
