package io.github.gattoclient.client;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

public class GattoMenuScreen extends Screen {
    
    public GattoMenuScreen(Text title) {
        super(title);
    }
    
    @Override
    protected void init() {
        int left = this.width / 2 - 100;
        int startY = this.height / 2 - 50;
        
        // Fullbright Button
        this.addDrawableChild(ButtonWidget.builder(
            getToggleText("Fullbright", GattoClientSettings.fullbright),
            button -> {
                GattoClientSettings.fullbright = !GattoClientSettings.fullbright;
                button.setMessage(getToggleText("Fullbright", GattoClientSettings.fullbright));
            }
        ).dimensions(left, startY, 200, 20).build());
        
        // Auto-Sprint Button
        this.addDrawableChild(ButtonWidget.builder(
            getToggleText("Auto-Sprint", GattoClientSettings.autoSprint),
            button -> {
                GattoClientSettings.autoSprint = !GattoClientSettings.autoSprint;
                button.setMessage(getToggleText("Auto-Sprint", GattoClientSettings.autoSprint));
            }
        ).dimensions(left, startY + 22, 200, 20).build());
        
        // Show FPS Button
        this.addDrawableChild(ButtonWidget.builder(
            getToggleText("Show FPS", GattoClientSettings.showFPS),
            button -> {
                GattoClientSettings.showFPS = !GattoClientSettings.showFPS;
                button.setMessage(getToggleText("Show FPS", GattoClientSettings.showFPS));
            }
        ).dimensions(left, startY + 44, 200, 20).build());
        
        // Show Coords Button
        this.addDrawableChild(ButtonWidget.builder(
            getToggleText("Show Coords", GattoClientSettings.showCoords),
            button -> {
                GattoClientSettings.showCoords = !GattoClientSettings.showCoords;
                button.setMessage(getToggleText("Show Coords", GattoClientSettings.showCoords));
            }
        ).dimensions(left, startY + 66, 200, 20).build());
        
        // HitIndicator Button
        this.addDrawableChild(ButtonWidget.builder(
            getToggleText("HitIndicator", GattoClientSettings.hitIndicator),
            button -> {
                GattoClientSettings.hitIndicator = !GattoClientSettings.hitIndicator;
                button.setMessage(getToggleText("HitIndicator", GattoClientSettings.hitIndicator));
            }
        ).dimensions(left, startY + 88, 200, 20).build());
        
        // Close Button
        this.addDrawableChild(ButtonWidget.builder(
            Text.literal("Close"),
            button -> this.close()
        ).dimensions(left, startY + 110, 200, 20).build());
    }
    
    private Text getToggleText(String name, boolean enabled) {
        return Text.literal(name + ": " + (enabled ? "§aON" : "§cOFF"));
    }
    
    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // Let Minecraft render the standard background/blur once
        super.renderBackground(context, mouseX, mouseY, delta);
        
        // Draw our custom panel
        int left = this.width / 2 - 120;
        int top = this.height / 2 - 70;
        int right = left + 240;
        int bottom = top + 210;
        
        // Dark background panel
        context.fill(left, top, right, bottom, 0xDD0F111A);
        
        // Accent top border
        context.fill(left, top, right, top + 3, 0xFF00ADB5);
        
        // Outer borders
        context.fill(left - 1, top, left, bottom, 0xFF303841);
        context.fill(right, top, right + 1, bottom, 0xFF303841);
        context.fill(left, bottom, right, bottom + 1, 0xFF303841);
    }
    
    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // super.render calls renderBackground and draws standard buttons
        super.render(context, mouseX, mouseY, delta);
        
        // Draw title text on top of the panel and background
        int top = this.height / 2 - 70;
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, top + 12, 0xFFFFFFFF);
    }
    
    @Override
    public boolean shouldPause() {
        return false;
    }
}
