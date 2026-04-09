package Model.quest;

public abstract class Quest {
    protected String id;
    protected String description;
    protected boolean completed = false;

    public Quest(String id, String description) {
        this.id = id;
        this.description = description;
    }

    public abstract void onEvent(String eventType, Object data);

    public boolean isCompleted() {
        return completed;
    }

    public String getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }
}
