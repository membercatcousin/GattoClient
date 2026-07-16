package io.github.gattoclient.client;

public class GattoClientSettings {
    public static boolean fullbright = false;
    public static boolean autoSprint = false;
    public static boolean showFPS = true;
    public static boolean showCoords = true;
    public static boolean hitIndicator = false;
    // Ticks between HitIndicator projection updates (reduce to lower CPU usage)
    public static int hitIndicatorInterval = 3;
    // Max distance to render HitIndicator boxes
    public static int hitIndicatorMaxDistance = 40;
}
