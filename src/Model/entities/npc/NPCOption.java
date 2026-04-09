package Model.entities.npc;

import java.util.function.Consumer;
import Model.entities.Player;

public class NPCOption {
    public final String label;
    public final Consumer<Player> handler;

    public NPCOption(String label, Consumer<Player> handler) {
        this.label = label;
        this.handler = handler;
    }
}
