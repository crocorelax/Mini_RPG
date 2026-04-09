package Model.quest;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import Model.entities.Player;

public class QuestManager {
    private static QuestManager instance;
    private Map<String, Quest> activeQuests = new HashMap<>();

    private QuestManager() {}

    public static QuestManager getInstance() {
        if (instance == null) instance = new QuestManager();
        return instance;
    }

    public void startQuest(String questId, Player player) {
        if (activeQuests.containsKey(questId)) {
            System.out.println("[Quête] Déjà active : " + questId);
            return;
        }

        Quest quest = switch (questId) {
            case "Quest1" -> new KillQuest(
                    "Quest1",
                    "Tuer 5 slimes dans la forêt",
                    "Slime",
                    5
            );
            case "Quest2" -> new KillQuest(
                    "Quest2",
                    "Tuer 3 goblin devant la caverne",
                    "Goblin",
                    3
            );
            default -> null;
        };

        if (quest != null) {
            activeQuests.put(quest.getId(), quest);
        } else {
            System.out.println("Quête inconnue : " + questId);
        }
    }

    public void notifyEvent(String eventType, Object data) {
        for (Quest q : activeQuests.values()) {
            q.onEvent(eventType, data);
        }
    }

    public void showQuestProgress() {
        for (Quest q : activeQuests.values()) {
            System.out.println("→ [" + q.getId() + "] " + q.getDescription() +
                    (q.isCompleted() ? " ✅" : " (en cours)"));
        }
    }
    
    public Collection<Quest> getActiveQuests() {
        return activeQuests.values();
    }
    
    public Quest getQuest(String id) {
        return activeQuests.get(id);
    }

    public void removeQuest(String id) {
        activeQuests.remove(id);
    }


}
