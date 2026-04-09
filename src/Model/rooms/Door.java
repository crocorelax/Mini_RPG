package Model.rooms;

public class Door {
    private float x, y;               
    private float width, height;      
    private String destinationRoomId; 
    private float spawnX, spawnY;

    public Door() {}

    public Door(float x, float y, float width, float height, String destinationRoom, float spawnX, float spawnY) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.destinationRoomId = destinationRoom;
        this.spawnX = spawnX;
        this.spawnY = spawnY;
    }

    public boolean isColliding(float px, float py, float entityWidth, float entityHeight) {
        return px < x + width && px + entityWidth > x &&
               py < y + height && py + entityHeight > y;
    }

    public float getX() { return x; }
    public float getY() { return y; }
    public float getWidth() { return width; }
    public float getHeight() { return height; }
    public String getDestinationRoomId() { return destinationRoomId; }
    public float getSpawnX() { return spawnX; }
    public float getSpawnY() { return spawnY; }

    public void setX(float x) { this.x = x; }
    public void setY(float y) { this.y = y; }
    public void setWidth(float width) { this.width = width; }
    public void setHeight(float height) { this.height = height; }
    public void setDestinationRoom(String destinationRoomId) { this.destinationRoomId = destinationRoomId; }
    public void setSpawnX(float spawnX) { this.spawnX = spawnX; }
    public void setSpawnY(float spawnY) { this.spawnY = spawnY; }
}
