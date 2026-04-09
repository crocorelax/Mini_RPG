package factory;

import org.newdawn.slick.SlickException;

import Facade.EntitySpawnerFacade;
import Model.Rarity;
import Model.rooms.Room;

public class RoomFactory {

    private RoomFactory() {} // static class

    public static Room createRoom(String id) throws SlickException {
        Room room;

        switch (id) {
            case "Forest" -> {
                room = new Room(id, "Ressources/Map/Map1_Forest_Int.tmx");
                room.setDescription("A winding forest path filled with slimes and secrets...");
                room.setRarity(Rarity.UNCOMMON);
            }
            case "Cave" -> {
                room = new Room(id, "res/maps/Map2_Cave.tmx");
                room.setDescription("A calm stone chamber with paths leading in all directions.");
                room.setRarity(Rarity.COMMON);
            }
            default -> {
                room = new Room(id, "res/maps/empty.tmx");
                room.setDescription("This is… empty… or… dev's mistake?");
                room.setRarity(Rarity.ERROR);
            }
        }

        // Spawner toutes les entités définies dans le Tiled map (monstres, NPCs, etc.)
        EntitySpawnerFacade.spawnEntities(room);

        return room;
    }
}
