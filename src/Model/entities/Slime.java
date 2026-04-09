package Model.entities;

import java.util.Random;
import java.util.List;

import org.newdawn.slick.Graphics;
import org.newdawn.slick.Color;
import org.newdawn.slick.SlickException;
import org.newdawn.slick.geom.Rectangle;

import EventBus.GameEventBus;
import Game.GameManager;
import Model.AnimationSet;
import Model.Rarity;
import Strategy.SlimeAttackStrategy;
import Strategy.CombatStrategy;

public class Slime extends Entity {

    private Random random = new Random();
    private float wanderTimer = 0;
    private int dx = 0, dy = 0;

    private float attackRange = 50f;
    private int attackCooldown = 1500;
    private float attackTimer = 0;
    private float hitCooldown = 3000;
    private float hitTimer = 0;

    private boolean dashing = false;
    private float dashSpeed = 600f;
    private float dashDistance = 120f;
    private float dashProgress = 0f;
    private float dashDirX = 0, dashDirY = 0;

    private CombatStrategy slimeAttack = new SlimeAttackStrategy();

    public void instanciateSlime(String name, float x, float y, int width, int height, int hp, int damage, int speed,
                                 int defense, Rarity rarity, AnimationSet animations) {
        this.name = name;
        this.hp = hp;
        this.maxHp = hp;
        this.damage = damage;
        this.speed = speed;
        this.defense = defense;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.rarity = rarity;
        this.animations = animations;
        this.color = Color.pink;
        this.widthHitBox = width - 16;
        this.heightHitBox = height / 2;

        entityHitbox = calcEntityHitbox();
    }

    @Override
    public void update(int delta) {
        super.update(delta);
        if (isDying) return;

        try {
            Player player = GameManager.getInstance().getPlayer();
            
            float px = player.getEntityHitbox().getCenterX();
            float py = player.getEntityHitbox().getCenterY();

            float centerX = entityHitbox.getCenterX();
            float centerY = entityHitbox.getCenterY();

            float distX = px - centerX;
            float distY = py - centerY;
            double distance = Math.hypot(distX, distY);

            if (attackTimer > 0) attackTimer -= delta;
            if (hitTimer > 0) hitTimer -= delta;

            float slowForHurt = isHurt ? 0.5f : 1f;

	         if (dashing) {
	             state = EntityState.ATTACKING;
	
	             float moveAmount = dashSpeed * delta / 1000f;
	             float remainingDistance = dashDistance - dashProgress;
	
	             if (moveAmount > remainingDistance) moveAmount = remainingDistance;
	
	             float moveX = dashDirX * moveAmount;
	             float moveY = dashDirY * moveAmount;
	
	             move(moveX, moveY, delta);  
	
	             dashProgress += moveAmount;
	
	             if (hitTimer <= 0 && entityHitbox.intersects(player.getEntityHitbox())) {
	                 slimeAttack.executeAttack(this, List.of(player), 0, 0, attackRange, 0);
	                 hitTimer = hitCooldown;
	             }
	
	             if (dashProgress >= dashDistance) dashing = false;
	
	             return; 
	         }


            if (distance < 200) {
                dx = (distX > 0) ? 1 : (distX < 0) ? -1 : 0;
                dy = (distY > 0) ? 1 : (distY < 0) ? -1 : 0;
            } else {
                wanderTimer -= delta;
                if (wanderTimer <= 0) {
                    dx = random.nextInt(3) - 1;
                    dy = random.nextInt(3) - 1;
                    wanderTimer = 1000 + random.nextInt(2000);
                }
            }

            move(dx * slowForHurt, dy * slowForHurt, delta);

            if (distance <= attackRange && attackTimer <= 0) {
                dashDirX = distX / (float) distance;
                dashDirY = distY / (float) distance;
                dashProgress = 0;
                dashing = true;
                attackTimer = attackCooldown;
            }

            int direction = Math.abs(distX) > Math.abs(distY)
                    ? (distX > 0 ? 3 : 2)
                    : (distY > 0 ? 0 : 1);
            animations.setDirection(direction);

            if (isHurt) state = EntityState.HURT;
            else state = (distance < 200) ? EntityState.RUNNING : EntityState.WALKING;

        } catch (SlickException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void render(Graphics g) {
        if (animations != null) {
            animations.render(state.toString(), x, y);
        }

        g.setColor(Color.red);
        g.drawString(name, x - width / 2, y - 30);
        g.setColor(Color.white);
        g.drawString("HP: " + hp + " DMG: " + damage, x - width / 2, y - 18);

        g.setColor(new Color(200, 0, 0, 30));
        g.fill(entityHitbox);
    }
    
    @Override
    protected Rectangle calcEntityHitbox() {
        return new Rectangle(x - widthHitBox / 2 +10, y, widthHitBox - 20, heightHitBox -20);
    }
    
    @Override
    protected Rectangle calcEntityHitbox(float x, float y) {
        return  new Rectangle(x - widthHitBox /2 +10, y, widthHitBox - 20, heightHitBox -20);
    }
    

	public void die() {
	    try {
			GameManager.getInstance().getPlayer().addXP(20);
		} catch (SlickException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	    GameEventBus.notify("ENTITY_KILLED", "Slime");
	}

}
