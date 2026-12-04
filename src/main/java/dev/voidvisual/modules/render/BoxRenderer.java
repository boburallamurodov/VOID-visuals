package dev.voidvisual.modules.render;

import dev.voidvisual.util.Colors;
import dev.voidvisual.util.Draw;
import dev.voidvisual.util.Projector;
import net.minecraft.client.gui.DrawContext;

/** Projects a world AABB to a screen rectangle and draws it. No allocations. */
public final class BoxRenderer {
    private BoxRenderer() {}

    public static double cx, cy; // screen centre of the last drawn box

    public static boolean draw(DrawContext c, double x0, double y0, double z0, double x1, double y1, double z1,
                               int rgb, boolean filled, float fillAlpha) {
        double minX = Double.MAX_VALUE, minY = Double.MAX_VALUE, maxX = -Double.MAX_VALUE, maxY = -Double.MAX_VALUE;
        for (int k = 0; k < 8; k++) {
            if (!Projector.project((k & 1) == 0 ? x0 : x1, (k & 2) == 0 ? y0 : y1, (k & 4) == 0 ? z0 : z1)) return false;
            double sx = Projector.sx, sy = Projector.sy;
            if (sx < minX) minX = sx;
            if (sx > maxX) maxX = sx;
            if (sy < minY) minY = sy;
            if (sy > maxY) maxY = sy;
        }
        if (maxX < 0 || minX > Projector.sw || maxY < 0 || minY > Projector.sh) return false;
        int ix0 = (int) minX, iy0 = (int) minY, ix1 = (int) maxX + 1, iy1 = (int) maxY + 1;
        int col = rgb | 0xFF000000;
        if (filled) c.fill(ix0, iy0, ix1, iy1, Colors.alpha(col, fillAlpha));
        Draw.outline(c, ix0, iy0, ix1, iy1, col);
        cx = (minX + maxX) * 0.5;
        cy = (minY + maxY) * 0.5;
        return true;
    }
}
