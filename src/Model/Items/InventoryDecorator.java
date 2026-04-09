package Model.Items;

import java.util.List;
import Model.entities.Player;

public abstract class InventoryDecorator implements IInventoryComponent {

    protected IInventoryComponent decoratedInventory;

    public InventoryDecorator(IInventoryComponent decoratedInventory) {
        this.decoratedInventory = decoratedInventory;
    }

    @Override
    public void addItem(Item item) {
        decoratedInventory.addItem(item);
    }

    @Override
    public void removeItem(Item item) {
        decoratedInventory.removeItem(item);
    }

    @Override
    public List<Item> getItems() {
        return decoratedInventory.getItems();
    }

    @Override
    public void useItem(Item item, Player player) {
        decoratedInventory.useItem(item, player);
    }
}
