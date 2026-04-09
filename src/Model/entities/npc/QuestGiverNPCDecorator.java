package Model.entities.npc;

import org.newdawn.slick.SlickException;
import Game.GameManager;
import Model.entities.Player;
import Model.quest.Quest;
import Model.quest.QuestManager;
import UI.DialogueUI;

import java.util.ArrayList;
import java.util.List;

public class QuestGiverNPCDecorator extends NPCDecorator implements NPCOptionProvider {

    private final String questId;
    private boolean questGiven = false;
    private boolean questCompletedAndClaimed = false;

    public QuestGiverNPCDecorator(NPC npc, String questId) {
        super(npc);
        this.questId = questId;
    }

    @Override
    public List<NPCOption> getOptions() {
        List<NPCOption> opts = new ArrayList<>();
        opts.add(new NPCOption(getOptionLabel(), this::onQuestOptionSelected));
        return opts;
    }

    private String getOptionLabel() {
        Quest q = QuestManager.getInstance().getQuest(questId);
        if (q == null && !questGiven) return "Accepter la quête : " + questId;
        if (q != null && q.isCompleted() && !questCompletedAndClaimed) return "Rendre la quête : " + questId;
        if (q != null && !q.isCompleted()) return "Parler de la quête : " + questId;
        return "Discuter de mission";
    }

    private void onQuestOptionSelected(Player player) {
        try {
            DialogueUI ui = GameManager.getInstance().getDialogueUI();
            QuestManager qm = QuestManager.getInstance();

            Quest q = qm.getQuest(questId);

            if (q == null && !questGiven) {
            	qm.startQuest(questId, player);
                ui.showDialogue(name, "J’ai une petite mission pour toi : " + QuestManager.getInstance().getQuest(questId).getDescription() + ".");
                questGiven = true;
                return;
            }

            if (q != null && !q.isCompleted()) {
                ui.showDialogue(name, "Continue tes efforts, tu y es presque !");
                return;
            }

            if (q != null && q.isCompleted() && !questCompletedAndClaimed) {
                ui.showDialogue(name, "Excellent travail ! Voici ta récompense !");
                player.addXP(150);
                questCompletedAndClaimed = true;
                qm.removeQuest(questId);
                
                player.addFlag("Quest1Finished");
                return;
            }

            ui.showDialogue(name, "Merci encore pour ton aide !");
        } catch (SlickException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void interact(Player player) {
        onQuestOptionSelected(player);
    }
}
