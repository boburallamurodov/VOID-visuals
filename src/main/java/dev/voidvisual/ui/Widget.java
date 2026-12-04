package dev.voidvisual.ui;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

public abstract class Widget {
    public int x, y, w;
    public static Widget dragging;

    public abstract int height();
    public abstract void render(DrawContext c, TextRenderer tr, int mx, int my);
    public boolean click(double mx, double my, int btn) { return false; }
    public void drag(double mx, double my) {}
    public void release() {}
    public boolean shown() { return true; }

    protected boolean hover(double mx, double my) { return mx >= x && mx < x + w && my >= y && my < y + height(); }
}
