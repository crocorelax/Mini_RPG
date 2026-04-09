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
import Strategy.CombatStrategy;
import Strategy.NormalBlowStrategy;

public class Goblin extends Entity {

    private Random random = new Random();
    private float wanderTimer = 0;
    private int dx = 0, dy = 0;

    private float attackRange = 80f;
    private int attackCooldown = 2000;
    private float attackTimer = 0;

    private boolean attacking = false;
    private float swingProgress = 0f;
    private float swingDuration = 600f;
    private float swingStartAngle, swingEndAngle;
    private float baseAngle = 0f;

    private CombatStrategy normalAttack = new NormalBlowStrategy(); // ✅

    public void instantiateGoblin(String name, float x, float y, int width, int height,
                                 int hp, int damage, int speed, int level,
                                 Rarity rarity, AnimationSet animations) {
        this.name = name;
        this.hp = hp;
        this.maxHp = hp;
        this.damage = damage;
        this.speed = speed;
        this.defense = level;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.rarity = rarity;
        this.animations = animations;
        this.color = Color.green;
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
            float gx = entityHitbox.getCenterX();
            float gy = entityHitbox.getCenterY();

            float distX = px - gx;
            float distY = py - gy;
            double distance = Math.hypot(distX, distY);

            if (attackTimer > 0) attackTimer -= delta;

            if (distance < 250 && !attacking) {
                dx = (distX > 0) ? 1 : (distX < 0) ? -1 : 0;
                dy = (distY > 0) ? 1 : (distY < 0) ? -1 : 0;
            } else if (!attacking) {
                wanderTimer -= delta;
                if (wanderTimer <= 0) {
                    dx = random.nextInt(3) - 1;
                    dy = random.nextInt(3) - 1;
                    wanderTimer = 1000 + random.nextInt(2000);
                }
            }

            if (!attacking)
                move(dx, dy, delta);

            if (!attacking && distance <= attackRange && attackTimer <= 0) {
                startAttack(distX, distY);
            }

            if (attacking) {
                swingProgress += delta;
                if (swingProgress >= swingDuration) {
                    attacking = false;
                    state = EntityState.IDLE;
                    attackTimer = attackCooldown;
                }
            }

            int direction = Math.abs(distX) > Math.abs(distY)
                    ? (distX > 0 ? 3 : 2)
                    : (distY > 0 ? 0 : 1);
            animations.setDirection(direction);

            if (isHurt) state = EntityState.HURT;
            else if (attacking) state = EntityState.ATTACKING;
            else state = (distance < 200) ? EntityState.RUNNING : EntityState.WALKING;

        } catch (SlickException e) {
            e.printStackTrace();
        }
    }

    private void startAttack(float distX, float distY) throws SlickException {
        attacking = true;
        swingProgress = 0;

        baseAngle = (float) Math.atan2(distY, distX);
        swingStartAngle = baseAngle - (float) Math.toRadians(35);
        swingEndAngle   = baseAngle + (float) Math.toRadians(35);

        normalAttack.executeAttack(
            this,
            List.of(GameManager.getInstance().getPlayer()),
            swingStartAngle, swingEndAngle,
            attackRange, swingDuration
        );
    }

    @Override
    public void render(Graphics g) {
        if (animations != null) {
            animations.render(state.toString(), x, y);
        }

        g.setColor(Color.white);
        g.drawString(name, x - width / 2, y - 30);
        g.drawString("HP: " + hp, x - width / 2, y - 18);

        g.setColor(new Color(0, 255, 0, 30));
        g.fill(entityHitbox);
    }

    @Override
    protected Rectangle calcEntityHitbox() {
        return new Rectangle(x - widthHitBox / 2 + 10, y, widthHitBox - 20, heightHitBox - 20);
    }

    @Override
    protected Rectangle calcEntityHitbox(float x, float y) {
        return new Rectangle(x - widthHitBox / 2 + 10, y, widthHitBox - 20, heightHitBox - 20);
    }

    @Override
    public void die() {
        try {
            GameManager.getInstance().getPlayer().addXP(40);
        } catch (SlickException e) {
            e.printStackTrace();
        }
        GameEventBus.notify("ENTITY_KILLED", "Goblin");
    }
}
