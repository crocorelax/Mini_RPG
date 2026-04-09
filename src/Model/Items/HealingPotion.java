package Model.Items;

import org.newdawn.slick.Image;
import org.newdawn.slick.SlickException;
import org.newdawn.slick.SpriteSheet;

import Game.GameManager;
import Model.Rarity;
import Model.entities.Player;

public class HealingPotion implements Item, PersistableItem, UsableItem {

    private int healValue;
    private Rarity rarity;
    private static SpriteSheet potionSheet;
    private Image image;

    public HealingPotion(int healValue) {
        this.healValue = healValue;
        this.rarity = determineRarity(healValue);
        this.image = getPotionImageForRarity(this.rarity);
    }

    private Rarity determineRarity(int healValue) {
        if (healValue <= 5) return Rarity.COMMON;
        else if (healValue <= 10) return Rarity.UNCOMMON;
        else if (healValue <= 15) return Rarity.RARE;
        else if (healValue <= 20) return Rarity.EPIC;
        else if (healValue <= 30) return Rarity.LEGENDARY;
        else return Rarity.MYTHICAL;
    }

    private Image getPotionImageForRarity(Rarity rarity) {
        try {
            if (potionSheet == null) {
                potionSheet = new SpriteSheet("/Ressources/Items/potions.png", 48, 48);
            }
            int col = switch (rarity) {
                case COMMON -> 0;
                case UNCOMMON -> 1;
                case RARE -> 2;
                case EPIC -> 3;
                case LEGENDARY -> 4;
                case MYTHICAL -> 5;
                default -> 0;
            };
            return potionSheet.getSubImage(col, 0);
        } catch (Exception e) {
            System.out.println("⚠️ Erreur chargement sprite potion : " + e.getMessage());
            return null;
        }
    }

    @Override
    public String getName() { return "Healing Potion"; }

    @Override
    public Rarity getRarity() { return rarity; }

    public int getHealValue() { return healValue; }

    public Image getImage() { return image; }

    public String getDescription() {
        return "Potion de soin (" + rarity + "), rend " + healValue + " HP";
    }

    @Override
    public String typeId() {
        return "HealingPotion";
    }

    @Override
    public String toData() {
        return Integer.toString(healValue);
    }
    
    @Override
    public void use(Player player) {
    	player.heal(this.getHealValue());
    }
}
