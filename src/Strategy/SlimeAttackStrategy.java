package Strategy;

import java.util.ArrayList;
import java.util.List;
import org.newdawn.slick.Color;
import Game.*;
import Model.entities.Entity;

public class SlimeAttackStrategy implements CombatStrategy {

    @Override
    public void executeAttack(Entity attacker, List<Entity> targets, double swingStart, double swingEnd, float attackRange, float attackDuration) {
    	try {
    		GameManager gm = GameManager.getInstance();	        List<Entity> snapshot = new ArrayList<>(targets);
	
	        for (Entity target : snapshot) {
	            if (target == attacker) continue;
	
	            float dx = target.getX() - attacker.getX();
	            float dy = target.getY() - attacker.getY();
	            double distance = Math.hypot(dx, dy);
	
	            if (distance <= attackRange  + attacker.getWidth()) {
	                int damage = attacker.getDamage();
	                target.takeDamage(damage);
	
	                // effet visuel
	                gm.addFloatingDamage(
	                		target.getX(), target.getY() - 10,
	                		target.getLastDamageTaken(),
	                        Color.red
	                );
	            }
	        }
    	}
        catch (Exception e) {
			// TODO: handle exception
        	e.printStackTrace();
		}
    }
}
