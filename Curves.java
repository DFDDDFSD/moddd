package ru.punchylite;

/** Кривые ударов. Только простая математика, без создания объектов. */
public final class Curves {
    public static final float PI = (float) Math.PI;

    private Curves() {}

    /** Замах: растёт и гаснет в первой трети удара. */
    public static float windup(float t) {
        return t < 0.3F ? (float) Math.sin(t / 0.3F * PI) : 0F;
    }

    /** Сам удар: резкий выброс и плавный возврат. */
    public static float strike(float t) {
        if (t < 0.15F) return 0F;
        float k = (t - 0.15F) / 0.85F;
        return (float) Math.sin(Math.sqrt(k) * PI);
    }
}
