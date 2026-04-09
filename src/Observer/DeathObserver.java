package Observer;

import Model.entities.Entity;

public interface DeathObserver {
    void onDeath(Entity e);
}
