package factory;

import org.newdawn.slick.SlickException;

import Game.GameManager;
import Model.AnimationSet;
import Model.Rarity;
import Model.entities.EntityState;
import Model.entities.Goblin;
import Model.rooms.Room;

public class GoblinFactory {

    
    public static Goblin createGoblin(String type, float x, float y, Room room) throws SlickException {
        Goblin goblin = new Goblin();
        goblin.setRoomParent(room);
        goblin.setDeathObserver(GameManager.getInstance()::handleDeath);

        GoblinData data = getGoblinData(type);
        AnimationSet anim = createAnimationsForGoblin(data.basePath, data.spriteSize, data.scale);

        goblin.instantiateGoblin(
                data.name,
                x, y,
                data.width, data.height,
                data.hp, data.damage, data.speed, data.level,
                data.rarity,
                anim
        );

        return goblin;
    }

    
    private static AnimationSet createAnimationsForGoblin(String basePath, int size, float scale) {
        AnimationSet anim = new AnimationSet();
        try {
            anim.addDirectionalAnimation(EntityState.IDLE.toString(), basePath + "/Idle.png", size, size, 4, 4, 200);
            anim.addDirectionalAnimation(EntityState.WALKING.toString(), basePath + "/Walk.png", size, size, 5, 4, 140);
            anim.addDirectionalAnimation(EntityState.RUNNING.toString(), basePath + "/Run.png", size, size, 7, 4, 100);
            anim.addDirectionalAnimation(EntityState.ATTACKING.toString(), basePath + "/Attack.png", size, size, 8, 4, 80);
            anim.addDirectionalAnimation(EntityState.HURT.toString(), basePath + "/Hurt.png", size, size, 4, 4, 200);
            anim.addDirectionalAnimation(EntityState.DYING.toString(), basePath + "/Death.png", size, size, 6, 4, 300);
            anim.addDirectionalAnimation(EntityState.RUN_ATTACK.toString(), basePath + "/Run_Attack.png", size, size, 6, 4, 50);
            anim.addDirectionalAnimation(EntityState.WALK_ATTACK.toString(),basePath + "/Walk_Attack.png", size, size, 6, 4, 60);
            anim.setScale(scale);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return anim;
    }

    
    private static class GoblinData {
        String name;
        int width, height;
        int hp, damage, speed, level;
        Rarity rarity;
        String basePath;
        int spriteSize;
        float scale;

        GoblinData(String name, int width, int height, int hp, int damage, int speed, int level,
                   Rarity rarity, String basePath, int spriteSize, float scale) {
            this.name = name;
            this.width = width;
            this.height = height;
            this.hp = hp;
            this.damage = damage;
            this.speed = speed;
            this.level = level;
            this.rarity = rarity;
            this.basePath = basePath;
            this.spriteSize = spriteSize;
            this.scale = scale;
        }
    }

    
    private static GoblinData getGoblinData(String type) {
        return switch (type) {
            case "Forest" -> new GoblinData(
                    "Forest Goblin", 64, 64, 25, 6, 80, 2, Rarity.UNCOMMON,
                    "Ressources/PNG/Orc1", 64, 2.0f
            );
            case "Cave" -> new GoblinData(
                    "Cave Goblin", 64, 64, 40, 10, 100, 3, Rarity.UNCOMMON,
                    "Ressources/PNG/orc2", 32, 2.0f
            );
            case "Lava" -> new GoblinData(
                    "Lava Goblin", 64, 64, 55, 14, 70, 4, Rarity.RARE,
                    "Ressources/PNG/orc3", 32, 2.0f
            );
            default -> new GoblinData(
                    "Generic Goblin", 64, 64, 20, 5, 70, 1, Rarity.COMMON,
                    "Ressources/PNG/GoblinForest", 32, 2.0f
            );
        };
    }
}
