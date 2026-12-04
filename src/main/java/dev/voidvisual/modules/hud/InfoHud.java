package dev.voidvisual.modules.hud;

import dev.voidvisual.core.Events;
import dev.voidvisual.setting.BoolSetting;
import dev.voidvisual.util.Colors;
import net.minecraft.client.gui.DrawContext;

public final class InfoHud extends HudModule {
    private final BoolSetting showFps = add(new BoolSetting("FPS", true));
    private final BoolSetting showCoords = add(new BoolSetting("Coordinates", true));
    private final BoolSetting background = add(new BoolSetting("Background", true));

    private int fps = -1, bx = Integer.MIN_VALUE, by, bz;
    private String fpsTxt = "", coordTxt = "";

    public InfoHud() {
        super("Info", "FPS and coordinates display.", 4, 4);
        listen(Events.Tick.class, e -> {
            if (mc.player == null) return;
            int f = mc.getCurrentFps();
            if (f != fps) { fps = f; fpsTxt = Integer.toString(f); }
            int x = mc.player.getBlockX(), y = mc.player.getBlockY(), z = mc.player.getBlockZ();
            if (x != bx || y != by || z != bz) { bx = x; by = y; bz = z; coordTxt = x + "  " + y + "  " + z; }
        });
    }

    private int lines() { return (showFps.on() ? 1 : 0) + (showCoords.on() ? 1 : 0); }

    @Override public int contentW() {
        int w = 40;
        if (mc.textRenderer != null) {
            if (showCoords.on()) w = Math.max(w, 36 + mc.textRenderer.getWidth(coordTxt) + 8);
            if (showFps.on()) w = Math.max(w, 36 + mc.textRenderer.getWidth(fpsTxt) + 8);
        }
        return w;
    }
    @Override public int contentH() { return Math.max(1, lines()) * 11 + 5; }

    @Override
    protected void draw(DrawContext c, float a) {
        if (lines() == 0) return;
        if (background.on()) HudPanel.draw(c, contentW(), contentH(), a);
        int y = 4;
        if (showFps.on()) {
            int col = fps >= 60 ? Colors.OK : fps >= 30 ? 0xFFFACC15 : Colors.DANGER;
            c.drawText(mc.textRenderer, "FPS", 9, y, Colors.alpha(Colors.MUTED, a), false);
            c.drawText(mc.textRenderer, fpsTxt, 35, y, Colors.alpha(col, a), false);
            y += 11;
        }
        if (showCoords.on()) {
            c.drawText(mc.textRenderer, "XYZ", 9, y, Colors.alpha(Colors.MUTED, a), false);
            c.drawText(mc.textRenderer, coordTxt, 35, y, Colors.alpha(Colors.TEXT, a), false);
        }
    }
}
