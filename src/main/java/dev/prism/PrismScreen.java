package dev.prism;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class PrismScreen extends Screen {
    private ButtonWidget hudBtn, fpsBtn, cpsBtn, coordsBtn, keysBtn, clockBtn, skyBtn, skyPresetBtn;

    public PrismScreen() {
        super(Text.literal("Prism Client"));
    }

    private static Text onOff(String name, boolean v) {
        return Text.literal(name + ": " + (v ? "ON" : "OFF"));
    }

    @Override
    protected void init() {
        int w = 150, h = 20, gap = 4;
        int left = this.width / 2 - w - 2;
        int right = this.width / 2 + 2;
        int y = this.height / 2 - 60;

        hudBtn = addDrawableChild(ButtonWidget.builder(onOff("HUD", PrismConfig.hud), b -> {
            PrismConfig.hud = !PrismConfig.hud;
            b.setMessage(onOff("HUD", PrismConfig.hud));
        }).dimensions(left, y, w, h).build());

        fpsBtn = addDrawableChild(ButtonWidget.builder(onOff("FPS", PrismConfig.fps), b -> {
            PrismConfig.fps = !PrismConfig.fps;
            b.setMessage(onOff("FPS", PrismConfig.fps));
        }).dimensions(right, y, w, h).build());

        y += h + gap;
        cpsBtn = addDrawableChild(ButtonWidget.builder(onOff("CPS", PrismConfig.cps), b -> {
            PrismConfig.cps = !PrismConfig.cps;
            b.setMessage(onOff("CPS", PrismConfig.cps));
        }).dimensions(left, y, w, h).build());

        coordsBtn = addDrawableChild(ButtonWidget.builder(onOff("Coords", PrismConfig.coords), b -> {
            PrismConfig.coords = !PrismConfig.coords;
            b.setMessage(onOff("Coords", PrismConfig.coords));
        }).dimensions(right, y, w, h).build());

        y += h + gap;
        keysBtn = addDrawableChild(ButtonWidget.builder(onOff("Keystrokes", PrismConfig.keystrokes), b -> {
            PrismConfig.keystrokes = !PrismConfig.keystrokes;
            b.setMessage(onOff("Keystrokes", PrismConfig.keystrokes));
        }).dimensions(left, y, w, h).build());

        clockBtn = addDrawableChild(ButtonWidget.builder(onOff("Clock", PrismConfig.clock), b -> {
            PrismConfig.clock = !PrismConfig.clock;
            b.setMessage(onOff("Clock", PrismConfig.clock));
        }).dimensions(right, y, w, h).build());

        y += h + gap + 8;
        skyBtn = addDrawableChild(ButtonWidget.builder(onOff("Custom Sky", PrismConfig.customSky), b -> {
            PrismConfig.customSky = !PrismConfig.customSky;
            b.setMessage(onOff("Custom Sky", PrismConfig.customSky));
        }).dimensions(left, y, w, h).build());

        skyPresetBtn = addDrawableChild(ButtonWidget.builder(
                Text.literal("Sky: " + PrismConfig.SKY_NAMES[PrismConfig.skyPreset]), b -> {
                    PrismConfig.nextSky();
                    b.setMessage(Text.literal("Sky: " + PrismConfig.SKY_NAMES[PrismConfig.skyPreset]));
                }).dimensions(right, y, w, h).build());

        y += h + gap + 8;
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(this.width / 2 - 75, y, 150, h).build());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, this.height / 2 - 85, 0xFFB388FF);
    }

    @Override
    public void close() {
        PrismConfig.save();
        super.close();
    }
}
