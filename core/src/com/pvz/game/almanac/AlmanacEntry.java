package com.pvz.game.almanac;

public class AlmanacEntry {
    private String name;
    private String imagePath;
    private String description;
    private String type; // "plant" or "zombie"

    public AlmanacEntry(String name, String imagePath, String description, String type) {
        this.name = name;
        this.imagePath = imagePath;
        this.description = description;
        this.type = type;
    }

    public String getName() { return name; }
    public String getImagePath() { return imagePath; }
    public String getDescription() { return description; }
    public String getType() { return type; }
}