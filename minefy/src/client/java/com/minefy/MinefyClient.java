package com.minefy;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
public class MinefyClient implements ClientModInitializer {
  public static final Logger LOG = LoggerFactory.getLogger("minefy");
  @Override public void onInitializeClient() {
    MusicPlayer p = MusicPlayer.I; p.scan();
    KeyBinding open = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.minefy.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_M, KeyBinding.Category.create(Identifier.of("minefy", "main"))));
    ClientTickEvents.END_CLIENT_TICK.register(mc -> { p.tick(); while (open.wasPressed()) if (mc.currentScreen == null && mc.player != null) mc.setScreen(new MinefyScreen()); });
    HudElementRegistry.attachElementAfter(VanillaHudElements.MISC_OVERLAYS, Identifier.of("minefy", "lyrics"), FloatingLyrics::render);
    HudElementRegistry.attachElementAfter(VanillaHudElements.MISC_OVERLAYS, Identifier.of("minefy", "topbar"), (ctx, tick) -> { if (MinecraftClient.getInstance().currentScreen == null) TopBar.render(ctx, 0f, 0f); });
    ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> p.stop());
    ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> p.audio.halt());
  }
}
