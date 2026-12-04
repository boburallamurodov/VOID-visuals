package dev.voidvisual.modules.render;

import dev.voidvisual.core.Category;
import dev.voidvisual.core.Events;
import dev.voidvisual.core.Module;
import dev.voidvisual.setting.BoolSetting;
import dev.voidvisual.setting.ColorSetting;
import dev.voidvisual.setting.ModeSetting;
import dev.voidvisual.setting.NumberSetting;
import dev.voidvisual.util.Colors;
import dev.voidvisual.util.Draw;
import dev.voidvisual.util.Projector;
import net.minecraft.block.entity.*;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.DyeColor;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.WorldChunk;

import java.util.Arrays;

public final class ChestEsp extends Module {
    private static final String[] NAMES = {"Chests", "Trapped chests", "Barrels", "Ender chests", "Shulker boxes", "Hoppers", "Furnaces"};
    private static final int[] DEF_COL = {0xF59E0B, 0xEF4444, 0xA16207, 0x8B5CF6, 0xEC4899, 0x9CA3AF, 0x6B7280};
    private static final boolean[] DEF_ON = {true, true, true, true, true, false, false};
    // Vanilla DyeColor order: white..black
    private static final int[] DYE = {0xF9FFFE, 0xF9801D, 0xC74EBD, 0x3AB3DA, 0xFED83D, 0x80C71F, 0xF38BAA, 0x474F52,
            0x9D9D97, 0x169C9C, 0x8932B8, 0x3C44AA, 0x835432, 0x5E7C16, 0xB02E26, 0x1D1D21};

    private final BoolSetting[] on = new BoolSetting[7];
    private final ColorSetting[] colors = new ColorSetting[7];
    private final BoolSetting dyeColor;
    private final ModeSetting mode = add(new ModeSetting("Mode", "Box", "Box", "Outline"));
    private final NumberSetting fill = add(new NumberSetting("Fill opacity %", 18, 0, 60, 1));
    private final NumberSetting dist = add(new NumberSetting("Distance limit", 64, 8, 256, 8));
    private final BoolSetting tracers = add(new BoolSetting("Tracers", false));
    private final NumberSetting tracerMax = add(new NumberSetting("Max tracers", 12, 1, 40, 1));

    private int n;
    private int[] bx = new int[128], by = new int[128], bz = new int[128], type = new int[128], rgb = new int[128];
    private int tickCount;

    public ChestEsp() {
        super("ChestESP", "Highlights storage blocks through walls.", Category.RENDER);
        for (int i = 0; i < 7; i++) {
            on[i] = add(new BoolSetting(NAMES[i], DEF_ON[i]));
            colors[i] = add(new ColorSetting(NAMES[i] + " color", DEF_COL[i]));
        }
        dyeColor = add(new BoolSetting("Shulker dye color", true));
        for (int i = 0; i < 7; i++) { final int k = i; colors[i].visible = () -> on[k].on() && !(k == 4 && dyeColor.on()); }
        dyeColor.visible = () -> on[4].on();
        fill.visible = () -> mode.index == 0;
        tracerMax.visible = tracers::on;
        listen(Events.Tick.class, e -> { if (tickCount++ % 10 == 0) scan(); });
        listen(Events.Hud.class, e -> draw(e.ctx));
    }

    @Override protected void onDisable() { n = 0; }

    private void scan() {
        if (mc.world == null || mc.player == null) { n = 0; return; }
        int pcx = (int) Math.floor(mc.player.getX()) >> 4, pcz = (int) Math.floor(mc.player.getZ()) >> 4;
        int r = (int) (dist.d() / 16) + 1;
        double max2 = dist.d() * dist.d(), px = mc.player.getX(), pz = mc.player.getZ();
        int i = 0;
        for (int cx = pcx - r; cx <= pcx + r; cx++) {
            for (int cz = pcz - r; cz <= pcz + r; cz++) {
                Chunk ch = mc.world.getChunk(cx, cz, ChunkStatus.FULL, false);
                if (!(ch instanceof WorldChunk wc)) continue;
                for (BlockEntity be : wc.getBlockEntities().values()) {
                    int t = typeOf(be);
                    if (t < 0 || !on[t].on()) continue;
                    int x = be.getPos().getX(), z = be.getPos().getZ();
                    double dx = x + 0.5 - px, dz = z + 0.5 - pz;
                    if (dx * dx + dz * dz > max2) continue;
                    if (i == bx.length) grow();
                    bx[i] = x; by[i] = be.getPos().getY(); bz[i] = z; type[i] = t;
                    int c = colors[t].rgb();
                    if (t == 4 && dyeColor.on() && be instanceof ShulkerBoxBlockEntity sb) {
                        DyeColor dc = sb.getColor();
                        if (dc != null) c = DYE[dc.ordinal()];
                    }
                    rgb[i] = c;
                    i++;
                }
            }
        }
        n = i;
    }

    private static int typeOf(BlockEntity be) {
        if (be instanceof TrappedChestBlockEntity) return 1;
        if (be instanceof ChestBlockEntity) return 0;
        if (be instanceof BarrelBlockEntity) return 2;
        if (be instanceof EnderChestBlockEntity) return 3;
        if (be instanceof ShulkerBoxBlockEntity) return 4;
        if (be instanceof HopperBlockEntity) return 5;
        if (be instanceof AbstractFurnaceBlockEntity) return 6;
        return -1;
    }

    private void grow() {
        int l = bx.length * 2;
        bx = Arrays.copyOf(bx, l); by = Arrays.copyOf(by, l); bz = Arrays.copyOf(bz, l);
        type = Arrays.copyOf(type, l); rgb = Arrays.copyOf(rgb, l);
    }

    private void draw(DrawContext c) {
        if (!Projector.ready || n == 0) return;
        boolean filled = mode.index == 0;
        float fa = fill.f() / 100f;
        double max2 = dist.d() * dist.d();
        int tracersLeft = tracers.on() ? tracerMax.i() : 0;
        for (int i = 0; i < n; i++) {
            double dx = bx[i] + 0.5 - Projector.camX, dy = by[i] + 0.5 - Projector.camY, dz = bz[i] + 0.5 - Projector.camZ;
            if (dx * dx + dz * dz > max2) continue;
            boolean chest = type[i] <= 1 || type[i] == 3;
            double p = chest ? 0.0625 : 0.0, top = chest ? 0.875 : 1.0;
            if (BoxRenderer.draw(c, bx[i] + p, by[i], bz[i] + p, bx[i] + 1 - p, by[i] + top, bz[i] + 1 - p, rgb[i], filled, fa) && tracersLeft > 0) {
                tracersLeft--;
                Draw.line(c, Projector.sw / 2, Projector.sh, (int) BoxRenderer.cx, (int) BoxRenderer.cy, Colors.alpha(rgb[i] | 0xFF000000, 0.7f));
            }
        }
    }
}
