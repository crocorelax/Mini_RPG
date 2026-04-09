package Model.entities.npc;

import Game.GameManager;
import Model.entities.Player;
import java.util.function.Predicate;
import java.util.function.Supplier;

import org.newdawn.slick.SlickException;

public class EvolvingNPCDecorator extends NPCDecorator {

    private Predicate<Player> condition; 
    private Supplier<NPC> nextFormSupplier;
    private boolean hasEvolved = false;

    public EvolvingNPCDecorator(NPC npc, Predicate<Player> condition, Supplier<NPC> nextFormSupplier) {
        super(npc);
        this.condition = condition;
        this.nextFormSupplier = nextFormSupplier;
    }

    @Override
    public void update(int delta) {
        super.update(delta);
        
        try {
	        if (hasEvolved) return;
	
	        Player player = GameManager.getInstance().getPlayer();
	
	        if (condition.test(player)) {
	            evolve();
	        }
        }catch (Exception e) {
        	e.printStackTrace();
		}
    }

    private void evolve() throws SlickException {
        hasEvolved = true;
        NPC newNpc = nextFormSupplier.get();
        
        var room = GameManager.getInstance().getCurrentRoom();
        
        NPC currentVisible = this; 

        room.replaceEntity(currentVisible, newNpc);
        
        System.out.println("[NPC] " + npc.getName() + " a évolué vers un nouveau comportement !");
    }
}
