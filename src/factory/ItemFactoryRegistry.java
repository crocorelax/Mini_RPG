package factory;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import Model.Items.*;

public final class ItemFactoryRegistry {
    private static final Map<String, Function<String, Item>> FACTORIES = new HashMap<>();

    private ItemFactoryRegistry() {}

    public static void register(String typeId, Function<String, Item> factory) {
        FACTORIES.put(typeId, factory);
    }

    public static Item create(String typeId, String data) {
        Function<String, Item> factory = FACTORIES.get(typeId);
        return factory != null ? factory.apply(data) : null;
    }

    static {
        register("HealingPotion", data -> new HealingPotion(Integer.parseInt(data)));
    }
}
