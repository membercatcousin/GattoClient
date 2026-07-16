package io.github.gattoclient.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class GattoClientClient implements ClientModInitializer {
	public static KeyBinding openMenuKey;

	@Override
	public void onInitializeClient() {
		// Register Right Shift keybinding to open our menu
		openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
			"key.gattoclient.open_menu",
			InputUtil.Type.KEYSYM,
			GLFW.GLFW_KEY_RIGHT_SHIFT,
			KeyBinding.Category.MISC
		));

		// End-tick listener for keypress, fullbright, auto-sprint and aimbot
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client.player == null) return;

			// Handle opening the menu
			while (openMenuKey.wasPressed()) {
				if (client.currentScreen == null) {
					client.setScreen(new GattoMenuScreen(Text.literal("Gatto Client")));
				}
			}

			// Apply Fullbright (Night Vision effect client-side)
			if (GattoClientSettings.fullbright) {
				client.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 220, 0, false, false, false));
			} else {
				// Remove Night Vision if it was added by our fullbright setting (has duration ~220)
				StatusEffectInstance effect = client.player.getStatusEffect(StatusEffects.NIGHT_VISION);
				if (effect != null && effect.getDuration() <= 220 && effect.getDuration() > 0) {
					client.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
				}
			}

			// Apply Auto-Sprint
			if (GattoClientSettings.autoSprint) {
				if (client.options.forwardKey.isPressed() && !client.player.isSneaking() && !client.player.horizontalCollision) {
					client.player.setSprinting(true);
				}
			}
		});

		// HUD rendering overlay
		HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
			GattoHUD.draw(drawContext);
		});
	}
}