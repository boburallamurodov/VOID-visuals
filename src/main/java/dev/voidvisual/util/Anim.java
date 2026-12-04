package dev.voidvisual.util;

/** Time-based exponential smoothing. Call Anim.frame() once per UI frame. */
public final class Anim {
    public static float dt = 0.016f;
    private static long last;

    public float v;

    public Anim(float init) { v = init; }

    public static void frame() {
        long n = System.nanoTime();
        dt = last == 0 ? 0.016f : Math.min(0.1f, (n - last) / 1e9f);
        last = n;
    }

    public float to(float target, float speed) {
        v += (target - v) * (1f - (float) Math.exp(-speed * dt));
        if (Math.abs(target - v) < 0.002f) v = target;
        return v;
    }

    public static float outCubic(float t) { float u = 1f - Math.max(0f, Math.min(1f, t)); return 1f - u * u * u; }
}
