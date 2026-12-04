package dev.voidvisual.util;

/**
 * CS2-style crosshair spread. No Minecraft types, so the maths can be tested on their own.
 *
 * <p>Two parts are summed into a target: a <i>steady</i> part (in the air, moving) and a <i>kick</i> that is added
 * by events (jump, landing, hit, crit) and decays exponentially. The shown value chases the target quickly when
 * it grows and recovers slower, the way the CS2 crosshair "blooms" and then settles. Units are GUI pixels.
 */
public final class SpreadModel {
    // Tunables, written by the module each frame.
    public float airSpread = 7f;      // steady spread while airborne
    public float moveSpread = 3f;     // steady spread at full walking speed
    public float sneakMul = 0.5f;     // steady spread multiplier while sneaking
    public float riseRate = 22f;      // 1/s, speed of growing
    public float fallRate = 8f;       // 1/s, speed of recovering
    public float kickDecay = 7f;      // 1/s, how fast event kicks fade
    public float max = 24f;           // hard cap for the total

    /** Horizontal speed (blocks/tick) that counts as "full" movement. Walking is ~0.22. */
    public static final float WALK_SPEED = 0.22f;

    private float value, kick;
    private boolean wasAirborne;

    public float value() { return value; }

    /** Adds an instant spread that then fades away. Safe to call from any module. */
    public void kick(float amount) {
        if (amount > 0f) kick = Math.min(max, kick + amount);
    }

    public void reset() { value = 0f; kick = 0f; wasAirborne = false; }

    /**
     * @param dt           seconds since the previous frame
     * @param airborne     player is not on the ground
     * @param hSpeed       horizontal speed in blocks per tick
     * @param sneaking     player is sneaking
     * @param extra        sum of external steady sources (other modules), pixels
     * @param landingKick  kick applied on the frame the player touches the ground (0 = off)
     */
    public float update(float dt, boolean airborne, float hSpeed, boolean sneaking, float extra, float landingKick) {
        if (dt <= 0f) return value;
        if (dt > 0.1f) dt = 0.1f;

        float steady = 0f;
        if (airborne) steady += airSpread;
        steady += moveSpread * Math.min(1.4f, Math.max(0f, hSpeed / WALK_SPEED));
        if (sneaking) steady *= sneakMul;
        steady += extra;

        if (wasAirborne && !airborne) kick(landingKick);
        wasAirborne = airborne;

        kick *= (float) Math.exp(-kickDecay * dt);
        if (kick < 0.01f) kick = 0f;

        float target = Math.min(max, steady + kick);
        float rate = target > value ? riseRate : fallRate;
        value += (target - value) * (1f - (float) Math.exp(-rate * dt));
        if (Math.abs(target - value) < 0.01f) value = target;
        return value;
    }
}
