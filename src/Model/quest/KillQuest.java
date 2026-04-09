package Model.quest;

public class KillQuest extends Quest {
    private String targetType;
    private int targetCount;
    private int currentCount = 0;

    public KillQuest(String id, String description, String targetType, int targetCount) {
        super(id, description);
        this.targetType = targetType;
        this.targetCount = targetCount;
    }

    @Override
    public void onEvent(String eventType, Object data) {
        if (completed) return;
        System.out.println("Verification de pk cela marche pas");
        if (eventType.equals("ENTITY_KILLED")) {
            System.out.println("Entity killed");

            String killedType = (String) data;
            System.out.println(killedType + " : " + targetType);

            if (killedType.equals(targetType)) {
                currentCount++;
                if (currentCount >= targetCount) {
                    completed = true;
                }
            }
        }
    }

    // 🟢 Pour l'affichage dans l'UI
    public int getCurrentCount() { return currentCount; }
    public int getTargetCount() { return targetCount; }
    public String getTargetType() { return targetType; }
}
