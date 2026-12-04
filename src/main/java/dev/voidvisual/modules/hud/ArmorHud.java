package dev.voidvisual.modules.hud;

import dev.voidvisual.setting.BoolSetting;
import dev.voidvisual.setting.ModeSetting;
import dev.voidvisual.ui.HudEditScreen;
import dev.voidvisual.util.Colors;
import dev.voidvisual.util.Draw;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

/** Armor icons with durability. Vertical layout is the original; Horizontal and the panel look come from build one. */
public final class ArmorHud extends HudModule {
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final int ROW = 20, BAR_W = 44, CELL = 34;

    private final ModeSetting layout = add(new ModeSetting("Layout", "Vertical", "Vertical", "Horizontal"));
    private final ModeSetting text = add(new ModeSetting("Text", "Numeric", "Numeric", "Percent", "Both", "None"));
    private final BoolSetting bar = add(new BoolSetting("Durability bar", true));
    private final BoolSetting background = add(new BoolSetting("Background", true));

    private final int[] lastRem = {-1, -1, -1, -1}, lastMax = {-1, -1, -1, -1}, lastMode = {-1, -1, -1, -1};
    private final String[] cache = {"", "", "", ""};

    public ArmorHud() { super("ArmorHUD", "Armor icons with durability bars.", 4, 90); }

    private boolean vertical() { return layout.index == 0; }

    @Override public int contentW() {
        if (!vertical()) return CELL * 4;
        return switch (text.index) { case 0 -> 76; case 1 -> 58; case 2 -> 104; default -> 50; };
    }
    @Override public int contentH() {
        if (vertical()) return ROW * 4 + 4;
        return text.index == 3 ? (bar.on() ? 28 : 24) : 34;
    }

    @Override
    protected void draw(DrawContext c, float a) {
        boolean editing = mc.currentScreen instanceof HudEditScreen;
        boolean any = false;
        for (EquipmentSlot s : SLOTS) if (!mc.player.getEquippedStack(s).isEmpty()) any = true;
        if (!any && !editing) return;
        int w = contentW(), h = contentH();
        if (background.on()) HudPanel.draw(c, w, h, a);
        boolean vert = vertical();

        for (int i = 0; i < 4; i++) {
            ItemStack st = mc.player.getEquippedStack(SLOTS[i]);
            int cx = vert ? 0 : i * CELL, cy = vert ? 2 + i * ROW : 0;
            int ix = vert ? 7 : cx + (CELL - 16) / 2, iy = vert ? cy + 1 : 3;
            if (st.isEmpty()) {
                Draw.roundRect(c, ix, iy, ix + 16, iy + 16, 3, Colors.alpha(0x22FFFFFF, a));
                continue;
            }
            c.drawItem(st, ix, iy);
            int max = st.getMaxDamage();
            if (max <= 0) continue;
            int rem = max - st.getDamage();
            int pct = Math.max(0, Math.min(100, Math.round(rem * 100f / max)));
            int col = Colors.alpha(Colors.DURABILITY[pct], a);
            if (text.index != 3) {
                if (rem != lastRem[i] || max != lastMax[i] || text.index != lastMode[i]) {
                    lastRem[i] = rem; lastMax[i] = max; lastMode[i] = text.index;
                    // horizontal cells are narrow: show one short value
                    cache[i] = switch (text.index) {
                        case 0 -> vert ? rem + "/" + max : Integer.toString(rem);
                        case 1 -> pct + "%";
                        default -> vert ? pct + "%  " + rem + "/" + max : pct + "%";
                    };
                }
            }
            if (vert) {
                if (text.index != 3) c.drawText(mc.textRenderer, cache[i], 28, cy + 2, col, false);
                if (bar.on()) durBar(c, 28, cy + 13, Math.min(BAR_W, w - 34), pct, col, a);
            } else {
                int by = 21;
                if (bar.on()) durBar(c, cx + 4, by, CELL - 8, pct, col, a);
                if (text.index != 3)
                    c.drawText(mc.textRenderer, cache[i], cx + (CELL - mc.textRenderer.getWidth(cache[i])) / 2,
                            bar.on() ? 25 : 22, col, false);
            }
        }
    }

    private static void durBar(DrawContext c, int x, int y, int w, int pct, int col, float a) {
        Draw.roundRect(c, x, y, x + w, y + 3, 1, Colors.alpha(0xFF0B0D12, 0.9f * a));
        int fw = Math.max(1, w * pct / 100);
        Draw.roundGradient(c, x, y, x + fw, y + 3, 1, col, Colors.lerp(col, Colors.alpha(0xFF000000, a), 0.35f), Draw.ALL);
    }
}
