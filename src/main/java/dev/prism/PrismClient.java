package dev.prism;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;

public class PrismClient implements ClientModInitializer {
    private static KeyBinding menuKey;
    private static final ArrayDeque<Long> clicks = new ArrayDeque<>();
    private static boolean wasDown = false;
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("h:mm a");

    private static final int ACCENT = 0xFFB388FF;
    private static final int PANEL = 0x90101018;

    @Override
    public void onInitializeClient() {
        PrismConfig.load();

        // Built-in resource pack (custom sun, moon, clouds). Always on, no setup needed.
        FabricLoader.getInstance().getModContainer("prismclient").ifPresent(container ->
                ResourceManagerHelper.registerBuiltinResourcePack(
                        Identifier.of("prismclient", "prism"),
                        container,
                        Text.literal("Prism Visuals"),
                        ResourcePackActivationType.ALWAYS_ENABLED));

        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.prism.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_L, "category.prism"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new PrismScreen());
                }
            }
            // CPS tracking (left mouse button, edge detection)
            long handle = client.getWindow().getHandle();
            boolean down = GLFW.glfwGetMouseButton(handle, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
            if (down && !wasDown) {
                clicks.add(System.currentTimeMillis());
            }
            wasDown = down;
            long now = System.currentTimeMillis();
            while (!clicks.isEmpty() && now - clicks.peekFirst() > 1000) {
                clicks.pollFirst();
            }
        });

        HudRenderCallback.EVENT.register((ctx, tickCounter) -> renderHud(ctx));
    }

    private static void renderHud(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!PrismConfig.hud || mc.player == null || mc.options.hudHidden || mc.getDebugHud().shouldShowDebugHud()) {
            return;
        }

        int x = 6, y = 6;
        if (PrismConfig.fps) y = line(ctx, mc, x, y, "FPS " + mc.getCurrentFps());
        if (PrismConfig.cps) y = line(ctx, mc, x, y, "CPS " + clicks.size());
        if (PrismConfig.coords) {
            y = line(ctx, mc, x, y, String.format("XYZ %d %d %d",
                    (int) Math.floor(mc.player.getX()), (int) Math.floor(mc.player.getY()), (int) Math.floor(mc.player.getZ())));
        }
        if (PrismConfig.clock) y = line(ctx, mc, x, y, LocalTime.now().format(TIME));

        if (PrismConfig.keystrokes) {
            int base = mc.getWindow().getScaledHeight() - 70;
            int bx = 10;
            key(ctx, mc, bx + 22, base, "W", mc.options.forwardKey.isPressed());
            key(ctx, mc, bx, base + 22, "A", mc.options.leftKey.isPressed());
            key(ctx, mc, bx + 22, base + 22, "S", mc.options.backKey.isPressed());
            key(ctx, mc, bx + 44, base + 22, "D", mc.options.rightKey.isPressed());
        }
    }

    private static int line(DrawContext ctx, MinecraftClient mc, int x, int y, String text) {
        int w = mc.textRenderer.getWidth(text);
        ctx.fill(x - 3, y - 2, x + w + 3, y + 10, PANEL);
        ctx.fill(x - 3, y - 2, x - 1, y + 10, ACCENT);
        ctx.drawText(mc.textRenderer, text, x + 2, y, 0xFFFFFFFF, true);
        return y + 14;
    }

    private static void key(DrawContext ctx, MinecraftClient mc, int x, int y, String label, boolean pressed) {
        ctx.fill(x, y, x + 20, y + 20, pressed ? 0xC0B388FF : PANEL);
        ctx.drawText(mc.textRenderer, label, x + 10 - mc.textRenderer.getWidth(label) / 2, y + 6,
                pressed ? 0xFF101018 : 0xFFFFFFFF, false);
    }
}
