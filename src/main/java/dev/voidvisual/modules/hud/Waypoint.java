package dev.voidvisual.modules.hud;

public final class Waypoint {
    public String name;
    public double x, y, z;
    public boolean hasY, enabled = true;
    public int color;

    // cached label so no strings are built per frame
    int cDist = -1, cFlags = -1;
    String cLabel = "";
    private String coords;

    public Waypoint(String name, double x, boolean hasY, double y, double z, int color) {
        this.name = name; this.x = x; this.hasY = hasY; this.y = y; this.z = z; this.color = color;
    }

    public String coords() {
        if (coords == null) coords = (int) Math.floor(x) + ", " + (hasY ? (int) Math.floor(y) + ", " : "") + (int) Math.floor(z);
        return coords;
    }

    public void invalidate() { coords = null; cDist = -1; }

    String label(int dist, boolean showName, boolean showDist) {
        int flags = (showName ? 1 : 0) | (showDist ? 2 : 0);
        if (dist != cDist || flags != cFlags) {
            cDist = dist; cFlags = flags;
            cLabel = showName && showDist ? name + "  " + dist + "m" : showName ? name : showDist ? dist + "m" : "";
        }
        return cLabel;
    }
}
