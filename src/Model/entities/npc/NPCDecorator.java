package Model.entities.npc;

import Model.entities.Player;
import org.newdawn.slick.Graphics;
import org.newdawn.slick.geom.Rectangle;

public abstract class NPCDecorator extends NPC {
	 protected NPC npc;

    public NPCDecorator(NPC npc) {
        super(npc);
        this.npc = npc;
    }

    @Override
    public void interact(Player player) {
    	npc.interact(player);
    }

    @Override
    public void render(Graphics g) {
    	npc.render(g);
    }

    @Override
    protected Rectangle calcEntityHitbox() {
        return npc.calcEntityHitbox();
    }

    @Override
    protected Rectangle calcEntityHitbox(float x, float y) {
        return npc.calcEntityHitbox(x, y);
    }
    
    public NPC getBaseNPC() {
        NPC current = npc;
        while (current instanceof NPCDecorator deco) {
            current = deco.npc;
        }
        return current;
    }
}
