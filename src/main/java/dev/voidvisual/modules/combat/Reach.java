package dev.voidvisual.modules.combat;

import dev.voidvisual.core.Category;
import dev.voidvisual.core.Module;
import dev.voidvisual.setting.NumberSetting;

public final class Reach extends Module {
    private final NumberSetting range = add(new NumberSetting("Range", 3.5, 3.0, 6.0, 0.1));

    public Reach() { super("Reach", "Extends your entity interaction range.", Category.COMBAT); }

    public double range() { return range.d(); }
}
