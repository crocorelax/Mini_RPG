package Model.entities.npc;

import Game.GameManager;
import Model.entities.Player;
import UI.DialogueUI;
import org.newdawn.slick.SlickException;

import java.util.ArrayList;
import java.util.List;

public class ChoiceMenuNPCDecorator extends NPCDecorator {

    public ChoiceMenuNPCDecorator(NPC npc) {
        super(npc);
    }

    @Override
    public void interact(Player player) {
        try {
            DialogueUI ui = GameManager.getInstance().getDialogueUI();

            List<NPCOption> options = new ArrayList<>();
            collectOptionsRecursively(this, options);

            if (options.isEmpty()) {
                super.interact(player);
                return;
            }

            List<String> labels = new ArrayList<>();
            List<Runnable> actions = new ArrayList<>();

            for (NPCOption opt : options) {
                labels.add(opt.label);
                actions.add(() -> opt.handler.accept(player));
            }

            ui.showChoices(
                name,
                "Que veux-tu faire ?",
                labels,
                actions.toArray(new Runnable[0])
            );

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void collectOptionsRecursively(NPC current, List<NPCOption> out) {
        if (current instanceof NPCOptionProvider p) {
            out.addAll(p.getOptions());
        }
        if (current instanceof NPCDecorator d) {
            collectOptionsRecursively(d.npc, out);
        }
    }
}
