package Model.Items;

import java.util.List;
import Model.entities.Player;

public interface IInventoryComponent {
    void addItem(Item item);
    void removeItem(Item item);
    List<Item> getItems();
    void useItem(Item item, Player player);
}
