package Model.entities;

import java.util.List;

import org.newdawn.slick.Graphics;
import org.newdawn.slick.Color;

import Model.AnimationSet;
import Model.Rarity;
import Model.entities.npc.NPC;
import Model.rooms.Room;
import org.newdawn.slick.geom.Rectangle;

import Game.RenderableObject;
import Observer.DeathObserver;
import Strategy.CombatStrategy;

public abstract class Entity implements RenderableObject {

    protected String name;
    protected String description;
    protected int hp;
    protected int maxHp;
    protected int damage;
    protected int speed;
    protected int defense;
    protected int lastDamageTaken;
    protected CombatStrategy combatStrategy;

    protected boolean isDying = false;
    protected int deathTimer = 0;
    protected DeathObserver deathObserver;

    protected boolean isHurt = false;
    protected int hurtTimer = 0;

    protected Rarity rarity;

    protected float x, y;
    protected int width, height;

    protected boolean attacking = false;
    protected float attackTimer = 0;
    protected float attackDuration = 200;
    protected float swingStartAngle = 0;
    protected float swingEndAngle = 0;

    protected Room roomParent;

    protected AnimationSet animations;
    protected Color color;
    protected EntityState state = EntityState.IDLE;
    protected int stateTimer = 0;
    protected int direction = 3;

    protected Rectangle entityHitbox;
    protected float widthHitBox, heightHitBox;
    
    public void takeDamage(int dmg) {
    	if(isDying) return;
    	
    	if(this instanceof NPC) return; // pas de degats aux NPCs
    	
        int actualDamage = Math.max(0, dmg - defense);
        hp -= actualDamage;
        lastDamageTaken = actualDamage;
        state = EntityState.HURT;
        isHurt = true;
        hurtTimer = 400;

        if (hp <= 0 && deathObserver != null) {
            if(!(this instanceof Player)) { deathTimer = 1800;}
            state = EntityState.DYING;
            isDying = true;
        }
    }

    public void setCombatStrategy(CombatStrategy strategy) { this.combatStrategy = strategy; }

    public void setDeathObserver(DeathObserver observer) { this.deathObserver = observer; }

    public float getX() { return x; }
    public float getY() { return y; }
    public void setX(float x) { this.x = x; }
    public void setY(float y) { this.y = y; }

    
    public void move(float dx, float dy, int delta) {
        float newX = x + dx * speed * delta / 1000f;
        float newY = y + dy * speed * delta / 1000f;
        
        Rectangle newHitbox = calcEntityHitbox(newX, newY);


        for (Rectangle r : roomParent.getCollisionBoxes()) {
            if (newHitbox.intersects(r)) {
                return;
            }
        }

        for (var c : roomParent.getCollisionCircles()) {
            if (newHitbox.intersects(c)) {
                return;
            }
        }

        x = newX;
        y = newY;
        entityHitbox = newHitbox;
    }


    public void update(int delta) {
        if (isDying) {
            deathTimer -= delta;
            if (deathTimer <= 0) {
                isDying = false;
                state = EntityState.DEAD;
                if (deathObserver != null) {
                    deathObserver.onDeath(this);
                }
            }
            return;
        }

        if (isHurt) {
            hurtTimer -= delta;
            if (hurtTimer <= 0) {
                isHurt = false;
                state = EntityState.RUNNING;
            }
        }
    }

    public void attack(List<Entity> targets, float swingStart, float swingEnd, float range, float duration) {
        if (combatStrategy != null) {
            attacking = true;
            attackTimer = duration;
            swingStartAngle = swingStart;
            swingEndAngle = swingEnd;
            combatStrategy.executeAttack(this, targets, swingStart, swingEnd, range, duration);
        }
    }

    public int getHp() { return hp; }
    public int getDamage() { return damage; }
    public int getSpeed() { return speed; }
    public int getDefense() { return defense; }
    public int getLastDamageTaken() { return lastDamageTaken; }
    public Rarity getRarity() { return rarity; }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public int getMaxHp() { return maxHp; }
    public CombatStrategy getCombatStrategy() { return combatStrategy; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public boolean isAttacking() { return attacking; }
    public float getAttackTimer() { return attackTimer; }
    public float getAttackDuration() { return attackDuration; }
    public float getSwingStartAngle() { return swingStartAngle; }
    public float getSwingEndAngle() { return swingEndAngle; }
    
    

    public Rectangle getEntityHitbox() {
		return entityHitbox;
	}

	public Room getRoomParent() { return roomParent; }
    public void setRoomParent(Room roomParent) { this.roomParent = roomParent; }

    public void setHp(int hp) { this.hp = hp; }

    public abstract void render(Graphics g);

	public float getRenderY() {
		
		return y + height;
	}
	
	protected abstract Rectangle calcEntityHitbox();
	
	protected abstract Rectangle calcEntityHitbox(float x, float y);
	
	public abstract void die();

}
