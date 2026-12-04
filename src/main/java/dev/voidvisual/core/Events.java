package dev.voidvisual.core;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;

/** Preallocated, reused event instances: posting never allocates. */
public final class Events {
    private Events() {}

    public static final EventBus BUS = new EventBus();

    public static final class Tick {}
    public static final class Hud { public DrawContext ctx; public float tickProgress; }
    public static final class Attack { public Entity target; public boolean crit; }
    /** Fired around the incoming velocity packet handler (packet event). */
    public static final class Velocity { public boolean post; }

    public static final Tick TICK = new Tick();
    public static final Hud HUD = new Hud();
    public static final Attack ATTACK = new Attack();
    public static final Velocity VELOCITY = new Velocity();
}
