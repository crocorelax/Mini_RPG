package factory;

import org.newdawn.slick.SlickException;

import Game.GameManager;
import Model.AnimationSet;
import Model.Rarity;
import Model.entities.EntityState;
import Model.entities.Slime;
import Model.rooms.Room;

public class SlimeFactory {

    // Factory principale
    public static Slime createSlime(String type, float x, float y, Room room) throws SlickException {
        Slime slime = new Slime();
        slime.setRoomParent(room);
        slime.setDeathObserver(GameManager.getInstance()::handleDeath);

        SlimeData data = getSlimeData(type);
        AnimationSet anim = createAnimationsForSlime(data.basePath, data.spriteSize, data.scale);

        slime.instanciateSlime(
                data.name,
                x, y,
                data.width, data.height,
                data.hp, data.damage, data.speed, data.level,
                data.rarity,
                anim
        );

        return slime;
    }

    // Méthode pour générer un AnimationSet depuis un dossier de sprites
    private static AnimationSet createAnimationsForSlime(String basePath, int size, float scale) {
        AnimationSet anim = new AnimationSet();
        try {
            anim.addDirectionalAnimation(EntityState.IDLE.toString(), basePath + "/Idle.png", size, size, 5,4,200);
            anim.addDirectionalAnimation(EntityState.WALKING.toString(), basePath + "/Walk.png", size, size, 7,4,160);
            anim.addDirectionalAnimation(EntityState.RUNNING.toString(), basePath + "/Run.png", size, size,7,4,160);
            anim.addDirectionalAnimation(EntityState.ATTACKING.toString(), basePath + "/Attack.png", size, size,9,4,200);
            anim.addDirectionalAnimation(EntityState.HURT.toString(), basePath + "/Hurt.png", size, size,4,4,100);
            anim.addDirectionalAnimation(EntityState.DYING.toString(), basePath + "/Death.png", size, size,9,4,200);
            anim.setScale(scale);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return anim;
    }

    // Classe interne pour stocker toutes les infos d’un slime
    private static class SlimeData {
        String name;
        int width, height;
        int hp, damage, speed, level;
        Rarity rarity;
        String basePath;
        int spriteSize;
        float scale;

        SlimeData(String name, int width, int height, int hp, int damage, int speed, int level, Rarity rarity, String basePath, int spriteSize, float scale) {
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

    // Retourne les données d’un slime selon son type
    private static SlimeData getSlimeData(String type) {
        return switch(type) {
            case "Forest" -> new SlimeData(
                    "Forest Slime", 64, 64, 20, 5, 60, 2, Rarity.UNCOMMON,
                    "Ressources/PNG/SlimeForest", 64, 2.0f
            );
            case "Cave" -> new SlimeData(
                    "Cave Slime", 64, 64, 35, 8, 100, 3, Rarity.UNCOMMON,
                    "Ressources/PNG/SlimeCave", 32, 2.0f
            );
            case "Lava" -> new SlimeData(
                    "Lava Slime", 64, 64, 50, 12, 50, 5, Rarity.RARE,
                    "Ressources/PNG/SlimeLava", 32, 2.0f
            );
            default -> new SlimeData(
                    "Generic Slime", 64, 64, 15, 4, 50, 1, Rarity.COMMON,
                    "Ressources/PNG/SlimeForest", 32, 2.0f
            );
        };
    }
}
