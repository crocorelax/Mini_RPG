package factory;

import org.newdawn.slick.Image;
import org.newdawn.slick.SlickException;

import Model.rooms.Decoration;
import Model.rooms.TreeType;
import Model.rooms.RockType;

public class DecorationFactory {

	private static final String BASE_PATH_TREES = "Ressources/PNG/Assets_separately/Trees_shadow/";
    private static final String BASE_PATH_OBJECTS = "Ressources/PNG/Objects_separately/";
    
    
    public static Decoration createTree(TreeType type, float x, float y, float scale) throws SlickException {
        Image sprite = new Image(BASE_PATH_TREES + type.getFileName() + ".png");
        float width = sprite.getWidth() * scale;
        float height = sprite.getHeight() * scale;
        return new Decoration(x, y, width, height, sprite);
    }

    public static Decoration createRock(RockType type, float x, float y, float scale) throws SlickException {
        Image sprite = new Image(BASE_PATH_OBJECTS + type.getFileName() + ".png");
        float width = sprite.getWidth() * scale;
        float height = sprite.getHeight() * scale;
        return new Decoration(x, y, width, height, sprite);
    }
}
