package io.github.gattoclient.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

public class GattoHUD {
    private static int hitIndicatorTick = 0;
    // cached boxes: each int[] = {minX, minY, maxX, maxY, color}
    private static final List<int[]> cachedHitBoxes = new ArrayList<>();

    public static void draw(DrawContext drawContext) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null && !client.options.hudHidden) {
            // Draw HitIndicator boxes
            if (GattoClientSettings.hitIndicator) {
                drawHitIndicator(drawContext, client);
            }
            
            if (!GattoClientSettings.showFPS && !GattoClientSettings.showCoords) return;

            String brand = "Gatto Client v1.0";
            drawContext.drawTextWithShadow(client.textRenderer, Text.literal(brand), 10, 10, 0xFF00ADB5);

            int yOffset = 22;

            if (GattoClientSettings.showFPS) {
                int fps = client.getCurrentFps();
                String fpsText = "FPS: " + fps;
                drawContext.drawTextWithShadow(client.textRenderer, Text.literal(fpsText), 10, yOffset, 0xFFE0E0E0);
                yOffset += 12;
            }

            if (GattoClientSettings.showCoords) {
                double x = client.player.getX();
                double y = client.player.getY();
                double z = client.player.getZ();
                String coords = String.format("XYZ: %.1f / %.1f / %.1f", x, y, z);
                drawContext.drawTextWithShadow(client.textRenderer, Text.literal(coords), 10, yOffset, 0xFFE0E0E0);
            }
        }
    }

    private static void drawHitIndicator(DrawContext drawContext, MinecraftClient client) {
        if (client.world == null || client.player == null) return;

        hitIndicatorTick++;
        int interval = Math.max(1, GattoClientSettings.hitIndicatorInterval);

        // Recompute cached boxes only on interval ticks
        if (hitIndicatorTick % interval == 0) {
            cachedHitBoxes.clear();

            double attackRange = 3.0; // Standard attack range in Minecraft
            for (Entity entity : client.world.getEntities()) {
                if (entity == client.player || !(entity instanceof LivingEntity)) continue;

                double distance = client.player.distanceTo(entity);
                if (distance > GattoClientSettings.hitIndicatorMaxDistance) continue;

                // Don't show entity if it's behind a block
                if (!isLineOfSightClear(client.player, entity, client)) continue;

                // Project corners and compute screen AABB
                Box box = entity.getBoundingBox();
                double[] xs = {box.minX, box.maxX};
                double[] ys = {box.minY, box.maxY};
                double[] zs = {box.minZ, box.maxZ};

                Integer minX = null, minY = null, maxX = null, maxY = null;
                for (int i = 0; i < 8; i++) {
                    double x = xs[i & 1];
                    double y = ys[(i >> 1) & 1];
                    double z = zs[(i >> 2) & 1];
                    int[] sp = projectToScreen(x, y, z, client);
                    if (sp == null) continue;
                    if (minX == null || sp[0] < minX) minX = sp[0];
                    if (minY == null || sp[1] < minY) minY = sp[1];
                    if (maxX == null || sp[0] > maxX) maxX = sp[0];
                    if (maxY == null || sp[1] > maxY) maxY = sp[1];
                }

                if (minX == null) continue; // all corners off-screen or behind camera

                boolean canHit = distance <= attackRange && isLineOfSightClear(client.player, entity, client);
                int color = canHit ? 0xFF00FF00 : 0xFFFF0000;

                cachedHitBoxes.add(new int[]{minX, minY, maxX, maxY, color});
            }
        }

        // Draw cached boxes each render (cheap)
        for (int[] b : cachedHitBoxes) {
            int left = b[0];
            int top = b[1];
            int right = b[2];
            int bottom = b[3];
            int color = b[4];
            drawHollowRect(drawContext, left, top, right, bottom, 2, color);
        }
    }

    private static void drawEntityBox(DrawContext drawContext, Entity entity, int color, MinecraftClient client) {
        Box box = entity.getBoundingBox();
        double[] xs = {box.minX, box.maxX};
        double[] ys = {box.minY, box.maxY};
        double[] zs = {box.minZ, box.maxZ};

        // Project all 8 corners to screen space
        int[][] corners = new int[8][2];
        boolean allClipped = true;
        
        for (int i = 0; i < 8; i++) {
            double x = xs[i & 1];
            double y = ys[(i >> 1) & 1];
            double z = zs[(i >> 2) & 1];
            
            int[] screenPos = projectToScreen(x, y, z, client);
            if (screenPos != null) {
                corners[i][0] = screenPos[0];
                corners[i][1] = screenPos[1];
                allClipped = false;
            }
        }

        if (allClipped) return;

        // Draw 12 edges of the cube
        // Bottom face
        drawLineSegment(drawContext, corners[0][0], corners[0][1], corners[1][0], corners[1][1], color);
        drawLineSegment(drawContext, corners[1][0], corners[1][1], corners[3][0], corners[3][1], color);
        drawLineSegment(drawContext, corners[3][0], corners[3][1], corners[2][0], corners[2][1], color);
        drawLineSegment(drawContext, corners[2][0], corners[2][1], corners[0][0], corners[0][1], color);

        // Top face
        drawLineSegment(drawContext, corners[4][0], corners[4][1], corners[5][0], corners[5][1], color);
        drawLineSegment(drawContext, corners[5][0], corners[5][1], corners[7][0], corners[7][1], color);
        drawLineSegment(drawContext, corners[7][0], corners[7][1], corners[6][0], corners[6][1], color);
        drawLineSegment(drawContext, corners[6][0], corners[6][1], corners[4][0], corners[4][1], color);

        // Vertical edges
        drawLineSegment(drawContext, corners[0][0], corners[0][1], corners[4][0], corners[4][1], color);
        drawLineSegment(drawContext, corners[1][0], corners[1][1], corners[5][0], corners[5][1], color);
        drawLineSegment(drawContext, corners[2][0], corners[2][1], corners[6][0], corners[6][1], color);
        drawLineSegment(drawContext, corners[3][0], corners[3][1], corners[7][0], corners[7][1], color);
    }

    private static int[] projectToScreen(double x, double y, double z, MinecraftClient client) {
        Vec3d cameraPos = client.player.getEyePos();
        Vec3d lookDir = client.player.getRotationVec(1.0f);
        
        // Get right and up vectors
        Vec3d right = lookDir.crossProduct(new Vec3d(0, 1, 0)).normalize();
        Vec3d up = right.crossProduct(lookDir).normalize();
        
        Vec3d relPos = new Vec3d(x, y, z).subtract(cameraPos);
        
        // Check if behind camera
        double dist = relPos.dotProduct(lookDir);
        if (dist <= 0.1) return null;

        double screenWidth = client.getWindow().getScaledWidth();
        double screenHeight = client.getWindow().getScaledHeight();
        
        double fov = client.options.getFov().getValue();
        double tanFOV = Math.tan(Math.toRadians(fov / 2.0));
        
        double projX = relPos.dotProduct(right) / (dist * tanFOV);
        double projY = relPos.dotProduct(up) / (dist * tanFOV);
        
        int screenX = (int) (screenWidth / 2.0 + projX * screenWidth / 2.0);
        int screenY = (int) (screenHeight / 2.0 - projY * screenHeight / 2.0);
        
        return new int[]{screenX, screenY};
    }

    private static void drawLineSegment(DrawContext drawContext, int x1, int y1, int x2, int y2, int color) {
        int dx = x2 - x1;
        int dy = y2 - y1;
        int steps = Math.max(Math.abs(dx), Math.abs(dy));
        
        if (steps == 0) return;
        
        for (int i = 0; i <= steps; i++) {
            int x = x1 + (dx * i) / steps;
            int y = y1 + (dy * i) / steps;
            drawContext.fill(x, y, x + 1, y + 1, color);
        }
    }

    private static void drawHollowRect(DrawContext drawContext, int left, int top, int right, int bottom, int thickness, int color) {
        if (left > right) { int t = left; left = right; right = t; }
        if (top > bottom) { int t = top; top = bottom; bottom = t; }
        // top
        drawContext.fill(left, top, right + 1, Math.min(top + thickness, bottom + 1), color);
        // bottom
        drawContext.fill(left, Math.max(bottom - thickness + 1, top), right + 1, bottom + 1, color);
        // left
        drawContext.fill(left, top, Math.min(left + thickness, right + 1), bottom + 1, color);
        // right
        drawContext.fill(Math.max(right - thickness + 1, left), top, right + 1, bottom + 1, color);
    }

    private static boolean isLineOfSightClear(Entity from, Entity to, MinecraftClient client) {
        if (client.world == null) return false;
        
        Vec3d fromEye = new Vec3d(from.getX(), from.getEyeY(), from.getZ());
        Vec3d toEye = new Vec3d(to.getX(), to.getEyeY(), to.getZ());
        
        // Simple LOS check using raycasting
        if (client.world.raycast(new net.minecraft.world.RaycastContext(
                fromEye,
                toEye,
                net.minecraft.world.RaycastContext.ShapeType.COLLIDER,
                net.minecraft.world.RaycastContext.FluidHandling.NONE,
                from
        )).getType() == net.minecraft.util.hit.HitResult.Type.MISS) {
            return true;
        }
        return false;
    }
}
