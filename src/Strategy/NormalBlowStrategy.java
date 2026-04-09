package Strategy;

import java.util.ArrayList;
import java.util.List;
import org.newdawn.slick.Color;
import Game.*;
import Model.entities.Entity;

public class NormalBlowStrategy implements CombatStrategy {

    @Override
    public void executeAttack(Entity attacker, List<Entity> targets, double swingStart, double swingEnd, float attackRange, float attackDuration) {
        try {
        	GameManager gm = GameManager.getInstance();	        
        	List<Entity> snapshot = new ArrayList<>(targets);
	
	        for (Entity target : snapshot) {
	            if (target == attacker) continue;
	
	            float dx = target.getX() - attacker.getX();
	            float dy = target.getY() - attacker.getY();
	            double dist = Math.hypot(dx, dy);
	            if (dist > attackRange + attacker.getWidth()) continue;
	
	            double angleToTarget = Math.atan2(dy, dx);
	
	            double normStart = normalizeAngle(swingStart);
	            double normEnd   = normalizeAngle(swingEnd);
	            double normTarget = normalizeAngle(angleToTarget);
	
	            boolean inArc = isBetweenAngles(normTarget, normStart, normEnd);
	
	            if (inArc) {
	                int damage = attacker.getDamage();
	                target.takeDamage(damage);
	
	                gm.addFloatingDamage(
	                	target.getX(), target.getY() - 10,
	                    target.getLastDamageTaken(),
	                    new Color(255, 100, 100));
	            }
	        }
        }
        catch(Exception e)
        {
        	e.printStackTrace();
        }
        
    }

    private boolean isBetweenAngles(double target, double start, double end) {
        if (start <= end)
            return target >= start && target <= end;
        else 
            return target >= start || target <= end;
    }

    private double normalizeAngle(double a) {
        while (a > Math.PI) a -= 2 * Math.PI;
        while (a < -Math.PI) a += 2 * Math.PI;
        return a;
    }
}
