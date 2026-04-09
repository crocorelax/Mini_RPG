package Model.entities.npc;

import Model.AnimationSet;
import Model.Rarity;
import Model.entities.Entity;
import Model.entities.Player;
import org.newdawn.slick.Graphics;
import org.newdawn.slick.Color;
import org.newdawn.slick.geom.Rectangle;

import EventBus.GameEventBus;

public abstract class NPC extends Entity {

    public NPC(String name, float x, float y, int width, int height) {
        this.name = name;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;

        this.widthHitBox = width * 0.8f;
        this.heightHitBox = height * 0.5f;
        this.entityHitbox = calcEntityHitbox();
    }
    
    protected NPC(NPC other) {
    	this.name = other.name;
        this.x = other.x;
        this.y = other.y;
        this.width = other.width;
        this.height = other.height;

        this.widthHitBox = other.widthHitBox;
        this.heightHitBox = other.heightHitBox;
        this.entityHitbox = other.calcEntityHitbox();
        
    }
    
    public void instanciateNPC(String name, float x, float y, int width, int height,
            Rarity rarity, AnimationSet animations) {
		this.name = name;
		this.x = x;
		this.y = y;
		this.width = width;
		this.height = height;
		this.rarity = rarity;
		this.animations = animations;
		
		this.widthHitBox = width * 0.8f;
		this.heightHitBox = height * 0.5f;
		
		this.entityHitbox = calcEntityHitbox();
	}

    public abstract void interact(Player player);

    @Override
    public void render(Graphics g) {
        if (animations != null) {
            animations.render(state.toString(), x, y);
        } else {
            g.setColor(Color.yellow);
            g.fillRect(x, y, width, height);
        }
        g.setColor(Color.green);
        
        int textWidth = g.getFont().getWidth(name);
        float centeredX = x - textWidth / 2f;  
        float textY = y - height - 30;         

        g.drawString(name, centeredX, textY);
    }

    @Override
    protected Rectangle calcEntityHitbox() {
        return new Rectangle(x - widthHitBox / 2, y + height - heightHitBox, widthHitBox, heightHitBox);
    }

    @Override
    protected Rectangle calcEntityHitbox(float x, float y) {
        return new Rectangle(x - widthHitBox / 2, y + height - heightHitBox, widthHitBox, heightHitBox);
    }
    
    public void die() {
	    
	    GameEventBus.notify("ENTITY_KILLED", "NPC");
	}
    
    public AnimationSet getAnimations() { return animations; }
    public void setAnimations(AnimationSet animations) { this.animations = animations; }
    
    
}
