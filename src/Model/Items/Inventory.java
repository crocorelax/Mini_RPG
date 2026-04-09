package Model.Items;

import java.util.ArrayList;
import java.util.List;
import Model.entities.Player;

public class Inventory implements IInventoryComponent {
    private List<Item> items;
    private int capacity;

    public Inventory(int capacity) {
        this.capacity = capacity;
        this.items = new ArrayList<>();
    }

    @Override
    public void addItem(Item item) {
        if (items.size() < capacity) items.add(item);
        else System.out.println("Inventaire plein !");
    }

    @Override
    public void removeItem(Item item) {
        items.remove(item);
    }

    @Override
    public List<Item> getItems() {
        return items;
    }

    @Override
    public void useItem(Item item, Player player) {
        if (item instanceof HealingPotion potion) {
            player.heal(potion.getHealValue());
            removeItem(item);
        }
    }

    public int getCapacity() {
        return capacity;
    }
}
