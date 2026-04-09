package Facade;

import org.newdawn.slick.SlickException;

import Model.entities.Entity;
import Model.rooms.Room;
import Model.rooms.SpawnPoint;
import factory.GoblinFactory;
import factory.NPCFactory;
import factory.SlimeFactory;

public class EntitySpawnerFacade {

    private EntitySpawnerFacade() {}

    public static void spawnEntities(Room room) throws SlickException {
        for (SpawnPoint sp : room.getSpawnPoints()) {
            Entity entity = createEntityByType(sp, room);
            room.addEntity(entity);
        }
    }

    // on trie la creation des entity selon npc ou monstre
    private static Entity createEntityByType(SpawnPoint sp, Room room) throws SlickException {
        return switch (sp.getEntityType()) {
            case "monster" -> createMonster(sp, room);
            case "npc"     -> NPCFactory.createFromSpawn(sp);
            default -> throw new IllegalArgumentException("Unknown entity type: " + sp.getEntityType());
        };
    }

    //Creation si monster, redélégue au factory correspondant
    private static Entity createMonster(SpawnPoint sp, Room room) throws SlickException {
        return switch (sp.getSubType()) {
            case "slime"  -> SlimeFactory.createSlime(room.getId(), sp.getX(), sp.getY(), room);
            case "goblin" -> GoblinFactory.createGoblin(room.getId(), sp.getX(), sp.getY(), room);
            default -> throw new IllegalArgumentException("Unknown monster subtype: " + sp.getSubType());
        };
    }
}
