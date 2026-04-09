package Model.entities.npc;

import Model.AnimationSet;
import Model.Rarity;
import Model.entities.Player;

public class SimpleNPC extends NPC {

    public SimpleNPC(String name, float x, float y, int width, int height, Rarity rarity, AnimationSet anim) {
        super(name, x, y, width, height);
        instanciateNPC(name, x, y, width, height, rarity, anim);
    }

    @Override
    public void interact(Player player) {
        System.out.println(name + " te regarde, mais ne dit rien...");
    }
}

