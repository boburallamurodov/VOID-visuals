package dev.voidvisual.modules.render;

import dev.voidvisual.core.Category;
import dev.voidvisual.core.Events;
import dev.voidvisual.core.Module;
import dev.voidvisual.mixin.SimpleOptionAccessor;
import dev.voidvisual.setting.NumberSetting;

public final class Fullbright extends Module {
    private final NumberSetting strength = add(new NumberSetting("Brightness", 12, 2, 16, 1));
    private double original = Double.NaN;

    public Fullbright() {
        super("Fullbright", "Night-vision style brightness via gamma override.", Category.RENDER);
        listen(Events.Tick.class, e -> {
            if (mc.options == null) return;
            if (Double.isNaN(original)) original = Math.min(1.0, mc.options.getGamma().getValue());
            apply(strength.d());
        });
    }

    @SuppressWarnings("unchecked")
    private void apply(double v) {
        if (mc.options.getGamma().getValue() != v) ((SimpleOptionAccessor<Double>) (Object) mc.options.getGamma()).vv$setValue(v);
    }

    @Override protected void onDisable() {
        if (mc.options != null && !Double.isNaN(original)) apply(original);
        original = Double.NaN;
    }
}
