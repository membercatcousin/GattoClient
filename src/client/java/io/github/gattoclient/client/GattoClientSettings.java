package io.github.gattoclient.client;

public class GattoClientSettings {
    public static boolean fullbright = true;
    public static boolean autoSprint = false;
    public static boolean showFPS = false;
    public static boolean showCoords = false;
    public static boolean hitIndicator = false;
    // Ticks between HitIndicator projection updates (reduce to lower CPU usage)
    public static int hitIndicatorInterval = 3;
    // Max distance to render HitIndicator boxes
    public static int hitIndicatorMaxDistance = 40;
}
