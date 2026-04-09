package Game;

import org.newdawn.slick.*;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import Model.Items.HealingPotion;
import Model.Items.Item;
import Model.entities.Entity;
import Model.entities.Player;
import Model.quest.QuestManager;
import Model.rooms.Door;
import Model.rooms.Room;
import UI.DialogueUI;
import UI.QuestUI;
import factory.RoomFactory;
import org.newdawn.slick.SlickException;

import EventBus.GameEventBus;

public class GameManager {

    private static GameManager instance;

    private Game game;
    private Player player;
    private Room currentRoom;
    
    private Camera camera;
    
    private QuestUI questUI = new QuestUI();
    private DialogueUI dialogueUI;

    
    private boolean isGameOver = false;


    private List<FloatingDamage> floatingDamages = new ArrayList<>();

    private GameManager() {}

    public static GameManager getInstance() throws SlickException {
        if (instance == null) {
            instance = new GameManager();
            instance.init();
        }
        return instance;
    }

    private void init() throws SlickException {
        currentRoom = RoomFactory.createRoom("Forest");
    }

    public void initGame(GameContainer gc) throws SlickException {
        camera = Camera.getInstance(gc.getWidth(), gc.getHeight());
        
        dialogueUI = new DialogueUI(gc.getWidth(), gc.getHeight());
        
        try {
            player = Player.load();
        } catch (Exception e) {
            player = null;
        }

        if (player == null) {
            player = new Player("Hero", 0, 0, 15, 10, 140, 1);

            player.pickUpItem(new HealingPotion(3));
            
        }
        
        player.setDeathObserver(GameManager.getInstance()::handleDeath);
        player.setRoomParent(currentRoom);

        setPlayerSpawnToCurrentRoom();
        
        GameEventBus.register((eventType, data) -> QuestManager.getInstance().notifyEvent(eventType, data));
        
    }

    public void update(GameContainer gc, int delta) throws SlickException {
        Input input = gc.getInput();
        
        if (isGameOver) {
            if (input.isKeyPressed(Input.KEY_SPACE) || input.isMousePressed(Input.MOUSE_LEFT_BUTTON)) {
                respawnPlayer();
                isGameOver = false;
            }
            return;
        }
        
        if (dialogueUI.isActive()) {
            dialogueUI.update(delta);
            dialogueUI.handleInput(gc.getInput());

            if (!dialogueUI.isShowingChoices()) {
                if (input.isKeyPressed(Input.KEY_SPACE) ||
                    input.isKeyPressed(Input.KEY_ENTER) ||
                    input.isMousePressed(Input.MOUSE_LEFT_BUTTON)) {
                    dialogueUI.hideDialogue();
                }
            }
            return;
        }




        //On update le joueur
        player.handleInput(input, currentRoom.getEntities(), delta);
        player.update(delta);
        
        //On update les entity
        for (Entity e : new ArrayList<>(currentRoom.getEntities())) {
            e.update(delta);
        }
        
        //On update les degats flottant
        Iterator<FloatingDamage> it = floatingDamages.iterator();
        while (it.hasNext()) if (it.next().update(delta)) it.remove();
        
        //On clean la room
        currentRoom.cleanup();
        
        //On verifie et si besoin on change de room
        checkRoomTransition();
    }

    public void render(GameContainer gc, Graphics g) throws SlickException {
    	
	    //on bouge la camera
        camera.update(player.getX(), player.getY(), currentRoom);

        //On décale le rendu visuel en fonction de la caméra
        g.translate(-camera.getX(), -camera.getY());

        //On affiche la room (s'occupe aussi d'afficher player)
        currentRoom.render(g);

        //on affiche les dégats flottant
        for (FloatingDamage fd : floatingDamages) fd.render(g);

        //On ne prend plus compte de la caméra pour dessiner l'HUD
        g.resetTransform();

        renderHUD(g, gc);
    }

    private void checkRoomTransition() throws SlickException {
        for (Door door : currentRoom.getDoors()) {
            if (door.isColliding(player.getX(), player.getY(), player.getWidth(), player.getHeight())) {
                setCurrentRoom(RoomFactory.createRoom(door.getDestinationRoomId()));
                player.setX(door.getSpawnX());
                player.setY(door.getSpawnY());
                player.setRoomParent(currentRoom);
                player.save();
                break;
            }
        }
    }

    private void renderHUD(Graphics g, GameContainer gc) {
    	g.setColor(Color.white);
    	g.drawString("HP: " + player.getHp() + " / " + player.getMaxHp(), 10, 25);

    	g.setColor(Color.yellow);
    	g.drawString("Niveau: " + player.getLevel(), 10, 45);

    	g.setColor(Color.cyan);
    	g.drawString("XP: " + player.getXP() + " / " + player.getXPToNextLevel(), 10, 60);
    	
    	// --- Barre d'XP ---
    	float barX = 10;
    	float barY = 80;
    	float barWidth = 200;
    	float barHeight = 10;

    	float xpRatio = (float) player.getXP() / player.getXPToNextLevel();

    	// fond gris
    	g.setColor(new Color(80, 80, 80));
    	g.fillRect(barX, barY, barWidth, barHeight);

    	// barre bleue selon progression
    	g.setColor(new Color(0, 150, 255));
    	g.fillRect(barX, barY, barWidth * xpRatio, barHeight);

    	// contour
    	g.setColor(Color.white);
    	g.drawRect(barX, barY, barWidth, barHeight);



        // --- Si l’inventaire UI n’est pas affiché, on montre la liste textuelle rapide ---
    	if (!(player.getInventory() instanceof UI.InventoryUI invUI && invUI.isVisible())) {
    	    g.drawString("Inventaire :", 10, 90);
    	    int offsetY = 110;  
            int index = 1;
            for (Item item : player.getInventory().getItems()) {
                g.drawString(index + ". " + item.getName() + " (" + item.getRarity() + ")", 10, offsetY);
                offsetY += 15;
                index++;
            }
        }
        
        int screenWidth = gc.getWidth();
        questUI.render(g, screenWidth);
        
        
        dialogueUI.render(g, gc);


        // --- Affichage du Game Over ---
        if (isGameOver) {
            g.setColor(new Color(255, 0, 0, 150));
            g.fillRect(0, 0, gc.getWidth(), gc.getHeight());
            g.setColor(Color.white);
            g.getFont().drawString(gc.getWidth() / 2f - 80, gc.getHeight() / 2f, "VOUS ÊTES MORT !");
        }

        // --- Si inventaire visuel actif, on le rend par-dessus ---
        if (player.getInventory() instanceof UI.InventoryUI invUI) {
            invUI.render(g);
        }
    }



    public void handleDeath(Entity e) {
        if (e instanceof Player) {
            System.out.println("💀 Player died — Game Over screen...");
            isGameOver = true;
            return;
        }

        //Important pour gestion de quêtes et reward
        e.die();

        // Supprime l'Entity de la salle
        currentRoom.addToRemove(e);

        System.out.println("On a enlevé : " + e.getName() + " de la salle : " + currentRoom.getId());
    }

    
    private void respawnPlayer() {
        try {
            Room newRoom = RoomFactory.createRoom(currentRoom.getId());
            setCurrentRoom(newRoom);

            player.setHp(player.getMaxHp());
            player.setX(currentRoom.getSpawnPoint().getX());
            player.setY(currentRoom.getSpawnPoint().getY());
            player.setRoomParent(currentRoom);

            floatingDamages.clear();
            
        } catch (SlickException ex) {
            ex.printStackTrace();
        }
    }



    public void addFloatingDamage(float x, float y, int damage, Color color) {
        floatingDamages.add(new FloatingDamage(x, y, damage, color));
    }

    private void setPlayerSpawnToCurrentRoom() {
        player.setX(currentRoom.getSpawnPoint().getX());
        player.setY(currentRoom.getSpawnPoint().getY());
    }
    
    
    
    
    public Game getGame() { return game; }
    public void setGame(Game game) { this.game = game; }

    public Player getPlayer() { return player; }
    public void setPlayer(Player player) { this.player = player; }

    public Room getCurrentRoom() { return currentRoom; }
    public void setCurrentRoom(Room room) {
        this.currentRoom = room;
    }

    public Camera getCamera() { return camera; }
    
    public DialogueUI getDialogueUI() {
        return dialogueUI;
    }

}
