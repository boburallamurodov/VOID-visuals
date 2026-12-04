package dev.voidvisual.core;

public enum Category {
    COMBAT("Combat"), RENDER("Render"), MOVEMENT("Movement"), PLAYER("Player"), MISC("Misc"), HUD("HUD");
    public final String label;
    Category(String l) { label = l; }
}
