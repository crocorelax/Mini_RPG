package Model.entities.npc;

import java.util.ArrayList;
import java.util.List;

import org.newdawn.slick.SlickException;

import Game.GameManager;

public class DialogueNPCDecorator extends NPCDecorator implements NPCOptionProvider {
    private final String dialogueText;
    private final String tutorialText;

    
    public DialogueNPCDecorator(NPC npc, String dialogueText) {
        super(npc);
        this.dialogueText = dialogueText;
        this.tutorialText = null;
    }
    
    public DialogueNPCDecorator(NPC npc, String dialogueText, String tutorialText) {
        super(npc);
        this.dialogueText = dialogueText;
        this.tutorialText = tutorialText;
    }

    @Override
    public List<NPCOption> getOptions() {
        List<NPCOption> opts = new ArrayList<>();
        if (dialogueText != null)
            opts.add(new NPCOption("Discuter avec " + name, player -> showDialogue(dialogueText)));
        if (tutorialText != null)
            opts.add(new NPCOption("Demander un tutoriel", player -> showDialogue(tutorialText)));
        return opts;
    }

    private void showDialogue(String text) {
        try {
            GameManager.getInstance().getDialogueUI().showDialogue(name, text);
        } catch (SlickException e) {
            e.printStackTrace();
        }
    }
}
