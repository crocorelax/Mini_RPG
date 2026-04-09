package Model.rooms;

public enum TreeType {
    AUTUMN_TREE1("Autumn_tree1"),
    AUTUMN_TREE2("Autumn_tree2"),
    AUTUMN_TREE3("Autumn_tree3"),

    BROKEN_TREE1("Broken_tree1"),
    BROKEN_TREE2("Broken_tree2"),
    BROKEN_TREE3("Broken_tree3"),
    BROKEN_TREE4("Broken_tree4"),
    BROKEN_TREE5("Broken_tree5"),
    BROKEN_TREE6("Broken_tree6"),
    BROKEN_TREE7("Broken_tree7"),

    BURNED_TREE1("Burned_tree1"),
    BURNED_TREE2("Burned_tree2"),
    BURNED_TREE3("Burned_tree3"),

    CHRISTMAS_TREE1("Christmas_tree1"),
    CHRISTMAS_TREE2("Christmas_tree2"),
    CHRISTMAS_TREE3("Christmas_tree3"),

    FLOWER_TREE1("Flower_tree1"),
    FLOWER_TREE2("Flower_tree2"),
    FLOWER_TREE2_1("Flower_tree2-1"),

    FRUIT_TREE1("Fruit_tree1"),
    FRUIT_TREE2("Fruit_tree2"),
    FRUIT_TREE3("Fruit_tree3"),

    MOSS_TREE1("Moss_tree1"),
    MOSS_TREE2("Moss_tree2"),
    MOSS_TREE3("Moss_tree3"),

    PALM_TREE1_1("Palm_tree1_1"),
    PALM_TREE1_2("Palm_tree1_2"),
    PALM_TREE1_3("Palm_tree1_3"),
    PALM_TREE2_1("Palm_tree2_1"),
    PALM_TREE2_2("Palm_tree2_2"),
    PALM_TREE2_3("Palm_tree2_3"),

    SNOW_CHRISTMAS_TREE1("Snow_christmass_tree"),
    SNOW_CHRISTMAS_TREE2("Snow_christmass_tree2"),
    SNOW_CHRISTMAS_TREE3("Snow_christmass_tree3"),

    SNOW_TREE1("Snow_tree1"),
    SNOW_TREE2("Snow_tree2"),
    SNOW_TREE3("Snow_tree3"),

    TREE1("Tree1"),
    TREE2("Tree2"),
    TREE3("Tree3");

    private final String fileName;

    TreeType(String fileName) {
        this.fileName = fileName;
    }

    public String getFileName() {
        return fileName;
    }
}
