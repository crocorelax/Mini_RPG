package Model.entities;

import java.io.*;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.newdawn.slick.Color;
import org.newdawn.slick.Graphics;
import org.newdawn.slick.Input;
import org.newdawn.slick.SlickException;
import org.newdawn.slick.geom.Rectangle;

import EventBus.GameEventBus;
import Game.GameManager;
import Model.AnimationSet;
import Model.Rarity;
import Model.Items.*;
import Model.entities.npc.NPC;
import Model.rooms.Room;
import Strategy.CombatStrategy;
import Strategy.NormalBlowStrategy;
import Strategy.HeavyBlowStrategy;
import UI.InventoryUI;

public class Player extends Entity {

    private static final String SAVE_FILE = "player_save.txt";

    private IInventoryComponent inventory;
    private String currentRoomId;
    private final CombatStrategy normalAttack = new NormalBlowStrategy();
    private final CombatStrategy heavyAttack = new HeavyBlowStrategy();

    private float attackRange = 100f;
    private float swingProgress = 0f;
    private float swingStartAngle = 0f;
    private float swingEndAngle = 0f;
    private float attackDuration = 300f;
    private int level = 1;
    private int xp = 0;
    private int xpToNextLevel = 100;
    private final Set<String> flags = new HashSet<>();

    public Player(String name, float x, float y, int hp, int damage, int speed, int defense) {
        this.name = name;
        this.hp = hp;
        this.maxHp = hp;
        this.damage = damage;
        this.speed = speed;
        this.defense = defense;
        this.x = x;
        this.y = y;
        this.width = 50;
        this.height = 50;
        this.rarity = Rarity.MYTHICAL;

        IInventoryComponent baseInv = new Inventory(20);
        this.inventory = new InventoryUI(baseInv, this);

        this.widthHitBox = width;
        this.heightHitBox = height / 2;
        entityHitbox = calcEntityHitbox();

        String path = "/Ressources/PNG/Swordsman_lvl2/With_shadow/";
        animations = new AnimationSet();
        int frameWidth = 64;
        int frameHeight = 64;

        try {
            animations.addDirectionalAnimation(EntityState.IDLE.toString(), path + "Swordsman_lvl2_Idle_with_shadow.png", frameWidth, frameHeight, 4, 4, 200);
            animations.addDirectionalAnimation(EntityState.WALKING.toString(), path + "Swordsman_lvl2_Walk_with_shadow.png", frameWidth, frameHeight, 5, 4, 140);
            animations.addDirectionalAnimation(EntityState.RUNNING.toString(), path + "Swordsman_lvl2_Run_with_shadow.png", frameWidth, frameHeight, 7, 4, 100);
            animations.addDirectionalAnimation(EntityState.ATTACKING.toString(), path + "Swordsman_lvl2_attack_with_shadow.png", frameWidth, frameHeight, 8, 4, 40);
            animations.addDirectionalAnimation(EntityState.RUN_ATTACK.toString(), path + "Swordsman_lvl2_Run_Attack_with_shadow.png", frameWidth, frameHeight, 6, 4, 50);
            animations.addDirectionalAnimation(EntityState.WALK_ATTACK.toString(), path + "Swordsman_lvl2_Walk_Attack_with_shadow.png", frameWidth, frameHeight, 6, 4, 60);
            animations.addDirectionalAnimation(EntityState.HURT.toString(), path + "Swordsman_lvl2_Hurt_with_shadow.png", frameWidth, frameHeight, 4, 4, 200);
            animations.addDirectionalAnimation(EntityState.DEAD.toString(), path + "Swordsman_lvl2_Death_with_shadow.png", frameWidth, frameHeight, 6, 4, 150);
            animations.setScale(3.0f);
        } catch (Exception e) {
            System.out.println("Erreur chargement animation Player : " + e.getMessage());
        }
    }

    public IInventoryComponent getInventory() { return inventory; }
    public String getCurrentRoomId() { return currentRoomId; }
    public int getLevel() { return level; }
    public int getXP() { return xp; }
    public int getXPToNextLevel() { return xpToNextLevel; }
    public Set<String> getFlags() { return flags; }

    public void moveTo(String roomId) {
        this.currentRoomId = roomId;
        save();
    }

    public void pickUpItem(Item item) {
        inventory.addItem(item);
        save();
    }

    public void useItem(Item item) {
        inventory.useItem(item, this);
        save();
    }

    public void addFlag(String flag) {
        flags.add(flag);
        save();
    }

    public void removeFlag(String flag) {
        flags.remove(flag);
        save();
    }

    public boolean hasFlag(String flag) { return flags.contains(flag); }

    public void addXP(int amount) {
        xp += amount;
        System.out.println("[XP] +" + amount + " (" + xp + "/" + xpToNextLevel + ")");
        while (xp >= xpToNextLevel) levelUp();
        save();
    }

    private void levelUp() {
        level++;
        xp -= xpToNextLevel;
        xpToNextLevel *= 1.5;
        int hpGain = 10 + (level * 2);
        int dmgGain = 2 + level;
        int defGain = 1 + (level / 2);
        maxHp += hpGain;
        hp = maxHp;
        damage += dmgGain;
        defense += defGain;
        if (speed < 15) speed += 1;
        try { GameManager.getInstance().addFloatingDamage(this.x, this.y, 1, Color.yellow); }
        catch (SlickException e) { e.printStackTrace(); }
        save();
    }

    public void handleInput(Input input, List<Entity> entities, int delta) {
        float dx = 0, dy = 0;
        if (input.isKeyPressed(Input.KEY_E)) this.interact(roomParent);
        boolean up = input.isKeyDown(Input.KEY_Z);
        boolean down = input.isKeyDown(Input.KEY_S);
        boolean left = input.isKeyDown(Input.KEY_Q);
        boolean right = input.isKeyDown(Input.KEY_D);
        boolean shift = input.isKeyDown(Input.KEY_LSHIFT) || input.isKeyDown(Input.KEY_RSHIFT);
        if (up) dy -= 1;
        if (down) dy += 1;
        if (left) dx -= 1;
        if (right) dx += 1;
        double len = Math.sqrt(dx * dx + dy * dy);
        if (len != 0) { dx /= len; dy /= len; }
        if ((dx != 0 || dy != 0) && !isAttacking()) {
            if (Math.abs(dx) > Math.abs(dy)) direction = (dx > 0) ? 2 : 1;
            else direction = (dy > 0) ? 0 : 3;
            animations.setDirection(direction);
        }
        float moveSpeed = shift ? 1.2f : 0.7f;
        move(dx * moveSpeed, dy * moveSpeed, delta);
        if (dx != 0 || dy != 0) {
            if (!isAttacking()) state = shift ? EntityState.RUNNING : EntityState.WALKING;
        } else if (!attacking) state = EntityState.IDLE;
        handleAttackInput(input, entities);
        handleInventoryInput(input);
    }

    private void handleInventoryInput(Input input) {
        if (this.inventory instanceof InventoryUI IVUI) IVUI.handleInput(input);

        int[] keys = {Input.KEY_1, Input.KEY_2, Input.KEY_3, Input.KEY_4, Input.KEY_5, Input.KEY_6};
        for (int i = 0; i < keys.length; i++) {
            if (input.isKeyPressed(keys[i])) {
                if (i < inventory.getItems().size()) {
                    Item item = inventory.getItems().get(i);
                    if (item instanceof UsableItem usable) { usable.use(this); inventory.removeItem(item);}
                }
            }
        }
    }

    private void handleAttackInput(Input input, List<Entity> entities) {
        if (attacking || attackTimer > 0) return;
        boolean heavy = input.isKeyDown(Input.KEY_LCONTROL) || input.isKeyDown(Input.KEY_RCONTROL);
        CombatStrategy strategy = heavy ? heavyAttack : normalAttack;
        double baseAngle = 0;
        int attackDir = animations.getDirection();
        if (input.isKeyDown(Input.KEY_UP)) { baseAngle = -Math.PI / 2; attackDir = 3; }
        else if (input.isKeyDown(Input.KEY_DOWN)) { baseAngle = Math.PI / 2; attackDir = 0; }
        else if (input.isKeyDown(Input.KEY_LEFT)) { baseAngle = Math.PI; attackDir = 1; }
        else if (input.isKeyDown(Input.KEY_RIGHT)) { baseAngle = 0; attackDir = 2; }
        else return;
        animations.setDirection(attackDir);
        attacking = true;
        swingProgress = 0f;
        attackTimer = heavy ? 2000f : 1000f;
        swingStartAngle = (float)(baseAngle - Math.toRadians(35));
        swingEndAngle = (float)(baseAngle + Math.toRadians(35));
        if (state == EntityState.RUNNING) state = EntityState.RUN_ATTACK;
        else if (state == EntityState.WALKING) state = EntityState.WALK_ATTACK;
        else state = EntityState.ATTACKING;
        float range = heavy ? attackRange * 0.8f : attackRange;
        strategy.executeAttack(this, entities, swingStartAngle, swingEndAngle, range, attackDuration);
    }

    @Override
    public void update(int delta) {
        super.update(delta);
        if (attacking) {
            swingProgress += delta / attackDuration;
            if (swingProgress >= 1f) { attacking = false; swingProgress = 0f; }
        }
        if (attackTimer > 0) { attackTimer -= delta; if (attackTimer < 0) attackTimer = 0; }
    }

    @Override
    public void render(Graphics g) {
        if (animations != null) animations.render(state.toString(), x, y);
        else { g.setColor(Color.blue); g.fillRect(x, y, width, height); }
    }

    

    public void heal(int healValue) {
        if ((hp + healValue) < maxHp) hp += healValue;
        else hp = maxHp;
        save();
    }

    public void interact(Room room) {
        NPC npc = room.getNearestNPC(this, 100f);
        if (npc != null) npc.interact(this);
        else System.out.println("Personne à qui parler ici.");
        save();
    }

    public void die() {
        GameEventBus.notify("ENTITY_KILLED", "Player");
        save();
    }

    public void save() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(SAVE_FILE))) {
            writer.println(name);
            writer.println(level);
            writer.println(xp);
            writer.println(x);
            writer.println(y);
            writer.println(hp);
            writer.println(damage);
            writer.println(speed);
            writer.println(defense);
            writer.println(currentRoomId);
            for (Item item : inventory.getItems())
                if (item instanceof HealingPotion potion)
                    writer.println("ITEM;HealingPotion;" + potion.getHealValue());
            for (String flag : flags) writer.println("FLAG;" + flag);
        } catch (IOException e) { e.printStackTrace(); }
    }

    public static Player load() {
        try (BufferedReader reader = new BufferedReader(new FileReader(SAVE_FILE))) {
            String name = reader.readLine();
            int level = Integer.parseInt(reader.readLine());
            int xp = Integer.parseInt(reader.readLine());
            float x = Float.parseFloat(reader.readLine());
            float y = Float.parseFloat(reader.readLine());
            int hp = Integer.parseInt(reader.readLine());
            int damage = Integer.parseInt(reader.readLine());
            int speed = Integer.parseInt(reader.readLine());
            int defense = Integer.parseInt(reader.readLine());
            String roomId = reader.readLine();
            Player p = new Player(name, x, y, hp, damage, speed, defense);
            p.moveTo(roomId);
            p.level = level;
            p.xp = xp;
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("ITEM;")) {
                    String[] parts = line.split(";");
                    if (parts.length == 3 && parts[1].equals("HealingPotion"))
                        p.getInventory().addItem(new HealingPotion(Integer.parseInt(parts[2])));
                } else if (line.startsWith("FLAG;")) {
                    String[] parts = line.split(";", 2);
                    if (parts.length == 2) p.addFlag(parts[1]);
                }
            }
            return p;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    protected Rectangle calcEntityHitbox() {
        return new Rectangle(x, y, widthHitBox, heightHitBox);
    }

    @Override
    protected Rectangle calcEntityHitbox(float x, float y) {
        return new Rectangle(x - widthHitBox / 2, y + height - heightHitBox - 10, widthHitBox, heightHitBox);
    }
}
