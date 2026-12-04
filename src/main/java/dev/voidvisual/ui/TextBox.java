package dev.voidvisual.ui;

import dev.voidvisual.util.Colors;
import dev.voidvisual.util.Draw;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

final class TextBox {
    final String hint; final boolean numeric; final int max;
    String text = "";
    int x, y, w, h = 18;
    boolean focused;

    TextBox(String hint, boolean numeric, int max) { this.hint = hint; this.numeric = numeric; this.max = max; }

    void set(int x, int y, int w) { this.x = x; this.y = y; this.w = w; }

    void render(DrawContext c, TextRenderer tr) {
        Draw.roundRect(c, x, y, x + w, y + h, 4, focused ? Colors.PANEL_HI : Colors.PANEL_LO);
        Draw.outline(c, x, y, x + w, y + h, focused ? Colors.ACCENT : Colors.BORDER);
        if (text.isEmpty() && !focused) c.drawText(tr, hint, x + 5, y + 5, Colors.MUTED, false);
        else {
            c.drawText(tr, text, x + 5, y + 5, Colors.TEXT, false);
            if (focused && (System.currentTimeMillis() / 500) % 2 == 0) c.fill(x + 5 + tr.getWidth(text), y + 4, x + 6 + tr.getWidth(text), y + 14, Colors.TEXT);
        }
    }

    boolean click(double mx, double my) {
        focused = mx >= x && mx < x + w && my >= y && my < y + h;
        return focused;
    }

    void type(int cp) {
        if (!Character.isBmpCodePoint(cp) || cp < 32 || text.length() >= max) return;
        char ch = (char) cp;
        if (numeric && !(Character.isDigit(ch) || ch == '-' || ch == '.')) return;
        text += ch;
    }

    void back() { if (!text.isEmpty()) text = text.substring(0, text.length() - 1); }

    void paste(String s) { if (s != null) for (int i = 0; i < s.length(); i++) type(s.charAt(i)); }
}
