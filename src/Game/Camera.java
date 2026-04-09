package Game;

import Model.rooms.Room;

public class Camera {
    private static Camera instance;

    private float x, y;
    private int width, height;

    private boolean followPlayer = true;
    private float forcedX, forcedY;

    private Camera(int width, int height) {
        this.width = width;
        this.height = height;
    }

    public static Camera getInstance(int width, int height) {
        if (instance == null) {
            instance = new Camera(width, height);
        }
        return instance;
    }

    
    public void update(float playerX, float playerY, Room room) {
        if (followPlayer) {
            x = playerX - width / 2f;
            y = playerY - height / 2f;
        } else {
            x = forcedX;
            y = forcedY;
        }

        //Ne pas sortir trop loin de la room quand on est sur les côtés
        float minX = -50;
        float minY = -50;
        float maxX = room.getWidth() - width + 50;
        float maxY = room.getHeight() - height + 50;

        if (x < minX) x = minX;
        if (x > maxX) x = maxX;
        if (y < minY) y = minY;
        if (y > maxY) y = maxY;
    }
    
    public void forcePosition(float x, float y) {
        followPlayer = false;
        this.forcedX = x;
        this.forcedY = y;
    }

    
    public void release() {
        followPlayer = true;
    }

    public float getX() { return x; }
    public float getY() { return y; }
}
