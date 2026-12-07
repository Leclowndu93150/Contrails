package com.leclowndu93150.contrails;

public final class WingTint {

    public static final int WHITE = 0xFFFFFF;

    private static final float LEFT = 22.0F / 64.0F;
    private static final float RIGHT = 46.0F / 64.0F;
    private static final float BOTTOM = 22.0F / 32.0F;
    private static final double GREY_SATURATION = 0.25;
    private static final double FULL_SATURATION = 0.6;
    private static final double MAX_STRENGTH = 0.85;

    private double red;
    private double green;
    private double blue;
    private double weight;

    public static int left(int width) {
        return Math.round(width * LEFT);
    }

    public static int right(int width) {
        return Math.round(width * RIGHT);
    }

    public static int top() {
        return 0;
    }

    public static int bottom(int height) {
        return Math.round(height * BOTTOM);
    }

    public void add(int red, int green, int blue, int alpha) {
        double opacity = alpha / 255.0;
        this.red += red * opacity;
        this.green += green * opacity;
        this.blue += blue * opacity;
        this.weight += opacity;
    }

    public int colour() {
        if (weight <= 0.0) return WHITE;

        double r = red / weight;
        double g = green / weight;
        double b = blue / weight;
        double max = Math.max(r, Math.max(g, b));
        double min = Math.min(r, Math.min(g, b));
        if (max <= 0.0) return WHITE;

        double t = Math.max(0.0, Math.min(1.0, ((max - min) / max - GREY_SATURATION) / (FULL_SATURATION - GREY_SATURATION)));
        double strength = MAX_STRENGTH * t * t * (3.0 - 2.0 * t);
        return channel(r / max, strength) << 16 | channel(g / max, strength) << 8 | channel(b / max, strength);
    }

    private static int channel(double normalised, double strength) {
        return (int) Math.round(255.0 * (1.0 - strength * (1.0 - normalised)));
    }
}
