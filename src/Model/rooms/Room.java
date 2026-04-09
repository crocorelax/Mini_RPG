package Model.rooms;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.newdawn.slick.Color;
import org.newdawn.slick.Graphics;
import org.newdawn.slick.Image;
import org.newdawn.slick.SlickException;
import org.newdawn.slick.geom.Ellipse;
import org.newdawn.slick.geom.Point;
import org.newdawn.slick.geom.Rectangle;
import org.newdawn.slick.tiled.TileSet;
import org.newdawn.slick.tiled.TiledMap;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import Game.Camera;
import Game.GameManager;
import Game.RenderableObject;
import Model.entities.Entity;
import Model.entities.Player;
import Model.entities.npc.NPC;
import Model.Items.Item;
import Model.Rarity;

public class Room {
    private String id;
    private String description;
    private Rarity rarity;

    private Point spawnPoint;
    private int width, height;

    private List<Item> Objects;
    private List<Entity> Entities;
    private List<Entity> ToRemove;
    
    private TiledMap tiledMap;
    private List<Rectangle> collisionBoxes;
    private List<Ellipse> collisionCircles;
    private List<Door> Doors;
    private List<Decoration> decorations;
    
    private List<SpawnPoint> spawnPoints = new ArrayList<>();


    private static boolean debug = false;

    public Room(String id, String mapPath) throws SlickException {
        this.id = id;

        this.Objects = new ArrayList<>();
        this.Entities = new ArrayList<>();
        this.ToRemove = new ArrayList<>();
        this.Doors = new ArrayList<>();
        this.collisionBoxes = new ArrayList<>();
        this.collisionCircles = new ArrayList<>();
        this.decorations = new ArrayList<>();

        this.tiledMap = new TiledMap(mapPath);

        this.width = tiledMap.getWidth() * tiledMap.getTileWidth() * 3;
        this.height = tiledMap.getHeight() * tiledMap.getTileHeight() * 3;

        loadObjectLayers();

        Map<String, Integer> objectGIDs = extractObjectGIDs(mapPath);
        loadDecorationsFromGIDs(objectGIDs);
    }

    private void loadObjectLayers() {
        for (int i = 0; i < tiledMap.getObjectGroupCount(); i++) {
            for (int j = 0; j < tiledMap.getObjectCount(i); j++) {
                float x = tiledMap.getObjectX(i, j) * 3f;
                float y = tiledMap.getObjectY(i, j) * 3f;
                float w = tiledMap.getObjectWidth(i, j) * 3f;
                float h = tiledMap.getObjectHeight(i, j) * 3f;

                switch (i) {
                    case 0: // Collisions rectangulaires
                        collisionBoxes.add(new Rectangle(x, y, w, h));
                        break;
                    case 1: // Collisions circulaires
                        x += w/2; y += h/2; w/=2; h/=2;
                        collisionCircles.add(new Ellipse(x, y, w, h));
                        break;
                    case 2: // Doors
                        String destRoom = tiledMap.getObjectProperty(i, j, "dest", "");
                        int destX = Integer.parseInt(tiledMap.getObjectProperty(i, j, "destX", "0"));
                        int destY = Integer.parseInt(tiledMap.getObjectProperty(i, j, "destY", "0"));
                        Doors.add(new Door((int)x, (int)y, (int)w, (int)h, destRoom, destX, destY));
                        break;
                    case 3: // Spawn
                        spawnPoint = new Point(x + w/2, y + h/2);
                        break;
                    case 4: // Monster spawns
                    	String entityType = tiledMap.getObjectProperty(i, j, "entityType", "monster"); // default monster
                    	String subType = tiledMap.getObjectProperty(i, j, "subType", "slime");        // default slime
                    	spawnPoints.add(new SpawnPoint(x + w/2, y + h/2, entityType, subType));
                        break;
                    case 5: // Monster spawns
                    	String entityType2 = tiledMap.getObjectProperty(i, j, "entityType", "npc"); // default npc
                    	String subType2 = tiledMap.getObjectProperty(i, j, "subType", "Gabriel Tutoriel"); // default
                    	spawnPoints.add(new SpawnPoint(x + w/2, y + h/2, entityType2, subType2));
                        break;
                }
            }
        }
    }

    private Map<String, Integer> extractObjectGIDs(String mapPath) {
        Map<String, Integer> gids = new HashMap<>();
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(mapPath);
            doc.getDocumentElement().normalize();

            NodeList objectGroups = doc.getElementsByTagName("objectgroup");

            for (int i = 0; i < objectGroups.getLength(); i++) {
                Element group = (Element) objectGroups.item(i);
                NodeList objects = group.getElementsByTagName("object");

                for (int j = 0; j < objects.getLength(); j++) {
                    Element obj = (Element) objects.item(j);
                    if (obj.hasAttribute("gid")) {
                        int gid = Integer.parseInt(obj.getAttribute("gid"));
                        gids.put(i + ":" + j, gid);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return gids;
    }

    private void loadDecorationsFromGIDs(Map<String, Integer> objectGIDs) {
        for (Map.Entry<String, Integer> entry : objectGIDs.entrySet()) {
            String[] keyParts = entry.getKey().split(":");
            int groupID = Integer.parseInt(keyParts[0]);
            int objectID = Integer.parseInt(keyParts[1]);

            float x = tiledMap.getObjectX(groupID, objectID) * 3f;
            float y = tiledMap.getObjectY(groupID, objectID) * 3f;
            float w = tiledMap.getObjectWidth(groupID, objectID) * 3f;
            float h = tiledMap.getObjectHeight(groupID, objectID) * 3f;

            int gid = entry.getValue();
            TileSet ts = tiledMap.findTileSet(gid);

            Image sprite = null;
            if (ts != null) {
                int localId = gid - ts.firstGID;
                int tilesPerRow = ts.tiles.getHorizontalCount();
                int tx = localId % tilesPerRow;
                int ty = localId / tilesPerRow;

                sprite = ts.tiles.getSprite(tx, ty);
            }

            float drawY = y;
            if (sprite == null) {
                decorations.add(new Decoration(x, drawY, w, h, new Color(255, 0, 255, 100)));
            } else {
                decorations.add(new Decoration(x, drawY, w, h, sprite));
            }
        }
        System.out.println("Décorations chargées : " + decorations.size());
    }

    public void render(Graphics g) {
        g.scale(3f, 3f);
        tiledMap.render(0, 0);
        g.resetTransform();

        try {
            Camera camera = GameManager.getInstance().getCamera();
            g.translate(-camera.getX(), -camera.getY());
        } catch (SlickException e) {
            e.printStackTrace();
        }

        try {
            List<RenderableObject> renderList = new ArrayList<>();

            renderList.addAll(Entities);
            renderList.add(GameManager.getInstance().getPlayer());
            renderList.addAll(decorations);

            renderList.sort(Comparator.comparing(RenderableObject::getRenderY));

            for (RenderableObject obj : renderList) {
                obj.render(g);
            }

            if (debug) {
                g.setColor(new Color(255, 0, 0, 80));
                for (Rectangle r : collisionBoxes) g.fill(r);
                for (Ellipse e : collisionCircles) g.fill(e);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }



    
    public boolean collides(Rectangle rect) { 
        for (Rectangle r : collisionBoxes) {
            if (rect.intersects(r)) return true;
        }
        for (Ellipse e : collisionCircles) {
            if (rect.intersects(e)) return true;
        }
        return false;
    }
    
    public NPC getNearestNPC(Player player, float maxDistance) {
        NPC nearest = null;
        float bestDist = Float.MAX_VALUE;

        for (Entity e : Entities) {
            if (e instanceof NPC npc) {
                float dx = npc.getX() - player.getX();
                float dy = npc.getY() - player.getY();
                float dist = (float) Math.sqrt(dx * dx + dy * dy);
                if (dist < bestDist && dist < maxDistance) {
                    bestDist = dist;
                    nearest = npc;
                }
            }
        }

        return nearest;
    }


    
    public void cleanup() {
        Entities.removeAll(ToRemove);
        ToRemove.clear();
    }

	public String getId() { return id; }
	public String getDescription() { return description; }
	public Rarity getRarity() { return rarity; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public Point getSpawnPoint() { return spawnPoint; }
    public List<Door> getDoors() { return Doors; }
    public List<Rectangle> getCollisionBoxes() { return collisionBoxes; }
    public List<Ellipse> getCollisionCircles() { return collisionCircles; }
    public List<Entity> getEntities() { return Entities; }
    public List<SpawnPoint> getSpawnPoints() { return spawnPoints; }
    

	public void setDescription(String string) { this.description = string; }
	public void setRarity(Rarity rarity) { this.rarity = rarity; }

	public void addEntity(Entity e) { Entities.add(e); }
	public void addObject(Item o) { Objects.add(o); }
	 public void addSpawnPoint(SpawnPoint sp) { spawnPoints.add(sp); }


	public boolean addToRemove(Entity e) {
		
		if (!Entities.contains(e)){ 
			return false;
		} 

		ToRemove.add(e); 
		
		return true; 
	}
	

	public void replaceEntity(Entity oldEntity, Entity newEntity) {
	    Entities.remove(oldEntity);
	    Entities.add(newEntity);
	}
}
