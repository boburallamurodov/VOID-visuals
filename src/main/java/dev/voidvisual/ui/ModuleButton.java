package dev.voidvisual.ui;

import dev.voidvisual.core.Module;
import dev.voidvisual.setting.Setting;
import dev.voidvisual.util.Anim;
import dev.voidvisual.util.Colors;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;

final class ModuleButton {
    static final int H = 18;
    static ModuleButton hovered;

    final Module m;
    private final String lower;
    private final List<Widget> widgets = new ArrayList<>();
    private final Anim hoverA = new Anim(0), enabledA, openA = new Anim(0);
    private boolean open;
    int x, y, w;

    ModuleButton(Module m) {
        this.m = m;
        this.lower = m.name.toLowerCase();
        enabledA = new Anim(m.enabled ? 1 : 0);
        for (Setting s : m.settings) if (!s.hidden) widgets.add(Widgets.create(s));
        for (int i = 0; i < m.actions.size(); i++) widgets.add(new Widgets.Button(m.actionNames.get(i), m.actions.get(i)));
        widgets.add(new Widgets.Bind(m));
    }

    boolean matches(String q) { return q.isEmpty() || lower.contains(q); }

    private int contentH() {
        int h = 6;
        for (int i = 0; i < widgets.size(); i++) if (widgets.get(i).shown()) h += widgets.get(i).height();
        return h;
    }

    int height() { return H + Math.round(contentH() * openA.v); }

    int render(DrawContext c, TextRenderer tr, int x, int y, int w, int mx, int my) {
        this.x = x; this.y = y; this.w = w;
        boolean hov = mx >= x && mx < x + w && my >= y && my < y + H;
        if (hov) hovered = this;
        float hv = hoverA.to(hov ? 1 : 0, 18), en = enabledA.to(m.enabled ? 1 : 0, 14), op = openA.to(open ? 1 : 0, 14);
        int bg = Colors.lerp(Colors.PANEL, Colors.PANEL_HI, hv);
        if (en > 0.01f) bg = Colors.lerp(bg, 0xFF241C3D, en);
        c.fill(x, y, x + w, y + H, bg);
        if (en > 0.01f) c.fillGradient(x, y, x + Math.max(1, Math.round(3 * en)), y + H, Colors.ACCENT, Colors.ACCENT2);
        c.drawText(tr, m.name, x + 8, y + 5, Colors.lerp(Colors.MUTED, Colors.TEXT, Math.max(en, hv * 0.7f)), false);
        c.drawText(tr, open ? "-" : "+", x + w - 11, y + 5, Colors.MUTED, false);

        int animH = Math.round(contentH() * op);
        if (animH > 0) {
            c.enableScissor(x, y + H, x + w, y + H + animH);
            c.fill(x, y + H, x + w, y + H + animH, Colors.PANEL_LO);
            int wy = y + H + 3;
            for (int i = 0; i < widgets.size(); i++) {
                Widget wd = widgets.get(i);
                if (!wd.shown()) continue;
                wd.x = x + 7; wd.y = wy; wd.w = w - 14;
                wd.render(c, tr, mx, my);
                wy += wd.height();
            }
            c.disableScissor();
        }
        return H + animH;
    }

    boolean click(double mx, double my, int btn) {
        if (mx >= x && mx < x + w && my >= y && my < y + H) {
            if (btn == 0) m.toggle(); else if (btn == 1) open = !open;
            return true;
        }
        if (open && openA.v > 0.5f && mx >= x && mx < x + w && my < y + height()) {
            for (int i = 0; i < widgets.size(); i++) {
                Widget wd = widgets.get(i);
                if (wd.shown() && wd.click(mx, my, btn)) return true;
            }
        }
        return false;
    }
}
