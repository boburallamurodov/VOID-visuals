package dev.voidvisual.modules.combat;

import dev.voidvisual.core.Category;
import dev.voidvisual.core.Events;
import dev.voidvisual.core.Module;
import dev.voidvisual.setting.BoolSetting;
import dev.voidvisual.setting.NumberSetting;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.SlotActionType;

public final class AutoArmor extends Module {
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private final NumberSetting delay = add(new NumberSetting("Delay (ms)", 120, 0, 500, 10));
    private final BoolSetting replace = add(new BoolSetting("Replace worse armor", true));
    private long last;

    public AutoArmor() {
        super("AutoArmor", "Equips the best armor found in your inventory.", Category.COMBAT);
        listen(Events.Tick.class, e -> tick());
    }

    private void tick() {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.interactionManager == null || mc.currentScreen != null) return;
        long now = System.currentTimeMillis();
        if (now - last < delay.i()) return;
        for (int s = 0; s < 4; s++) {
            EquipmentSlot es = SLOTS[s];
            ItemStack cur = p.getEquippedStack(es);
            float curScore = score(cur, es);
            if (!cur.isEmpty() && (curScore < 0 || !replace.on())) continue; // elytra etc. stay put
            int best = -1;
            float bestScore = curScore;
            for (int i = 0; i < 36; i++) {
                float sc = score(p.getInventory().getStack(i), es);
                if (sc > bestScore) { bestScore = sc; best = i; }
            }
            if (best < 0) continue;
            // empty slot: shift-click the item in; occupied: shift-click the worn piece out first
            int slot = cur.isEmpty() ? (best < 9 ? best + 36 : best) : 5 + s;
            mc.interactionManager.clickSlot(p.playerScreenHandler.syncId, slot, 0, SlotActionType.QUICK_MOVE, p);
            last = now;
            return;
        }
    }

    private static float score(ItemStack st, EquipmentSlot es) {
        if (st.isEmpty()) return -1;
        EquippableComponent eq = st.get(DataComponentTypes.EQUIPPABLE);
        if (eq == null || eq.slot() != es) return -1;
        AttributeModifiersComponent am = st.get(DataComponentTypes.ATTRIBUTE_MODIFIERS);
        if (am == null) return -1;
        float armor = 0, tough = 0;
        for (AttributeModifiersComponent.Entry en : am.modifiers()) {
            if (en.attribute().equals(EntityAttributes.ARMOR)) armor += (float) en.modifier().value();
            else if (en.attribute().equals(EntityAttributes.ARMOR_TOUGHNESS)) tough += (float) en.modifier().value();
        }
        if (armor <= 0) return -1;
        float dur = st.getMaxDamage() > 0 ? 1f - (float) st.getDamage() / st.getMaxDamage() : 1f;
        return armor + tough * 0.8f + dur * 0.5f;
    }
}
