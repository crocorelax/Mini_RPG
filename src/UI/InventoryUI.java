	package UI;
	
	import org.newdawn.slick.*;
	import java.util.List;
	
	import Model.Items.*;
	import Model.entities.Player;
	
	public class InventoryUI extends InventoryDecorator {
	
	    private boolean visible = false;
	    private Player player;
	
	    private Image inventoryBackground;
	
	    private final int slotSize = 96;  
	    private final int offsetX = 24;    
	    private final int offsetY = 24;    
	    private final int startX = 400;
	    private final int startY = 300;
	    private final int cols = 5;
	    private final int rows = 2;
	    private final int LineWidth = 6;
	    
	    private static final java.awt.Font AWT_FONT = new java.awt.Font("Serif", java.awt.Font.BOLD, 24);
	    private static final TrueTypeFont FONT = new TrueTypeFont(AWT_FONT, false);
	
	    public InventoryUI(IInventoryComponent decoratedInventory, Player player) {
	        super(decoratedInventory);
	        this.player = player;
	
	        try {
	            inventoryBackground = new Image("/Ressources/UI/inventory_bg.png", false, Image.FILTER_NEAREST);
	        } catch (Exception e) {
	            System.out.println("⚠️ Impossible de charger l'image d'inventaire : " + e.getMessage());
	            inventoryBackground = null;
	        }
	    }
	
	    public void toggle() { visible = !visible; }
	    public boolean isVisible() { return visible; }
	
	    public void handleInput(Input input) {
	        if (input.isKeyPressed(Input.KEY_I)) toggle();
	    }
	
	    public void render(Graphics g) {
	        if (!visible) return;
	
	        if (inventoryBackground != null) {
	            inventoryBackground.draw(
	            		startX - inventoryBackground.getHeight()/2,
	            		startY - inventoryBackground.getWidth()/2,
	            		2.0f);
	        } else {
	            g.setColor(new Color(60, 30, 15, 200));
	            g.fillRect(startX, startY, 400, 250);
	        }
	
	        List<Item> items = getItems();
	        int index = 0;
	        for (int r = 0; r < rows; r++) {
	            for (int c = 0; c < cols; c++) {
	                int slotX = startX + c * (slotSize + offsetX) - slotSize/2 + LineWidth;
	                int slotY = startY + r * (slotSize + offsetY) + slotSize/2 + LineWidth;
	
	                if (index < items.size()) {
	                    Item item = items.get(index);
	                    try {
	                        if (item.getImage() != null) {
	                            item.getImage().draw(slotX + 4, slotY + 4, 2.0f);
	                        } else {
	                            g.drawString(item.getName().substring(0, 1), slotX + 20, slotY + 18);
	                        }
	                    } catch (Exception e) {
	                        g.drawString("?", slotX + 20, slotY + 18);
	                    }
	                }
	                index++;
	            }
	        }
	
	        int infoY = startY + rows * (slotSize + offsetY) + slotSize;
	        int infoX = startX - slotSize/2 + LineWidth;
	
	        int panelHeight = 120;
	        int panelWidth = cols * (slotSize + offsetX) - offsetX;
	
	        g.setColor(new Color(60, 30, 15, 220));
	        g.fillRoundRect(infoX - 10, infoY - 5, panelWidth, panelHeight, 15);
	        
	        g.setColor(new Color(220, 200, 150)); 
	        FONT.drawString(infoX, infoY, "Nom : " + player.getName());
	        FONT.drawString(infoX, infoY + 40, "HP : " + player.getHp() + " / " + player.getMaxHp());
	        FONT.drawString(infoX, infoY + 80, "ATK : " + player.getDamage());
	        FONT.drawString(infoX + 120, infoY + 80, "DEF : " + player.getDefense());
	        FONT.drawString(infoX + 240, infoY + 80, "VIT : " + player.getSpeed());
	    }
	}
