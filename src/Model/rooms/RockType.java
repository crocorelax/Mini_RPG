package Model.rooms;

public enum RockType {
    ROCK1_1("Rock1_1"),
    ROCK1_2("Rock1_2"),
    ROCK1_3("Rock1_3"),
    ROCK1_4("Rock1_4"),
    ROCK1_5("Rock1_5"),

    ROCK2_1("Rock2_1"),
    ROCK2_2("Rock2_2"),
    ROCK2_3("Rock2_3"),
    ROCK2_4("Rock2_4"),
    ROCK2_5("Rock2_5"),

    ROCK3_1("Rock3_1"),
    ROCK3_2("Rock3_2"),
    ROCK3_3("Rock3_3"),
    ROCK3_4("Rock3_4"),
    ROCK3_5("Rock3_5"),

    ROCK4_1("Rock4_1"),
    ROCK4_2("Rock4_2"),
    ROCK4_3("Rock4_3"),
    ROCK4_4("Rock4_4"),
    ROCK4_5("Rock4_5"),

    ROCK5_1("Rock5_1"),
    ROCK5_2("Rock5_2"),
    ROCK5_3("Rock5_3"),
    ROCK5_4("Rock5_4"),
    ROCK5_5("Rock5_5"),

    ROCK6_1("Rock6_1"),
    ROCK6_2("Rock6_2"),
    ROCK6_3("Rock6_3"),
    ROCK6_4("Rock6_4"),
    ROCK6_5("Rock6_5"),

    ROCK7_1("Rock7_1"),
    ROCK7_2("Rock7_2"),
    ROCK7_3("Rock7_3"),
    ROCK7_4("Rock7_4"),
    ROCK7_5("Rock7_5"),

    ROCK8_1("Rock8_1"),
    ROCK8_2("Rock8_2"),
    ROCK8_3("Rock8_3"),
    ROCK8_4("Rock8_4"),
    ROCK8_5("Rock8_5");

    private final String fileName;

    RockType(String fileName) {
        this.fileName = fileName;
    }

    public String getFileName() {
        return fileName;
    }
}
