package Model.rooms;

public class SpawnPoint {
    private float x;
    private float y;
    private String entityType; // "monster", "npc", etc.
    private String subType;    // "slime", "goblin", etc.

    public SpawnPoint(float x, float y, String entityType, String subType) {
        this.x = x;
        this.y = y;
        this.entityType = entityType;
        this.subType = subType;
    }

    public float getX() { return x; }
    public float getY() { return y; }
    public String getEntityType() { return entityType; }
    public String getSubType() { return subType; }
}
