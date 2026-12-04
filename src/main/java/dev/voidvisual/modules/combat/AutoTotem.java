package dev.voidvisual.modules.combat;

import dev.voidvisual.core.Category;
import dev.voidvisual.core.Events;
import dev.voidvisual.core.Module;
import dev.voidvisual.setting.BoolSetting;
import dev.voidvisual.setting.NumberSetting;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;

public final class AutoTotem extends Module {
    private final BoolSetting always = add(new BoolSetting("Always keep", false));
    private final NumberSetting health = add(new NumberSetting("Health threshold", 10, 1, 20, 1));
    private final NumberSetting delay = add(new NumberSetting("Delay (ms)", 150, 0, 500, 10));
    private long last;

    public AutoTotem() {
        super("AutoTotem", "Keeps a totem of undying in your offhand.", Category.COMBAT);
        health.visible = () -> !always.on();
        listen(Events.Tick.class, e -> tick());
    }

    private void tick() {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.interactionManager == null || mc.currentScreen != null) return;
        if (p.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) return;
        if (!always.on() && p.getHealth() + p.getAbsorptionAmount() > health.d()) return;
        long now = System.currentTimeMillis();
        if (now - last < delay.i()) return;
        for (int i = 0; i < 36; i++) {
            if (p.getInventory().getStack(i).isOf(Items.TOTEM_OF_UNDYING)) {
                int slot = i < 9 ? i + 36 : i;
                mc.interactionManager.clickSlot(p.playerScreenHandler.syncId, slot, 40, SlotActionType.SWAP, p);
                last = now;
                return;
            }
        }
    }
}
