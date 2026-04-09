package Strategy;

import java.util.List;

import Model.entities.Entity;

public interface CombatStrategy {
    void executeAttack(Entity attacker, List<Entity> targets, double swingStart, double swingEnd, float attackRange, float attackDuration);
}
