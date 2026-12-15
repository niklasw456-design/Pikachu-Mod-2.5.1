package de.texturemixer.gui;

import de.texturemixer.MixerConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Reiter "Cosmetic": schaltet den Funkenhasen (Schulter-Begleiter, Original von Luca, MIT) an und stellt ihn ein.
 * Schalter: Aktiv, Seite, Animationen. Regler: Höhe, Vor/Zurück, Seitenabstand, Größe.
 */
public class CosmeticScreen extends Screen {

    private record Slider(String name, double min, double max, java.util.function.DoubleSupplier get,
                          java.util.function.DoubleConsumer set, int y) {}

    private final Screen parent;
    private final java.util.List<Slider> sliders = new java.util.ArrayList<>();
    private int pxL, pxR, pyT, pyB;
    private int sx, sw;
    private int dragging = -1;
    private boolean wasLeft, mouseInit;

    public CosmeticScreen(Screen parent) {
        super(Component.literal("Cosmetic"));
        this.parent = parent;
    }

    private Button hit(int x, int y, int w, int h, Runnable r) {
        Button b = Button.builder(Component.empty(), btn -> r.run()).bounds(x, y, w, h).build();
        b.setAlpha(0f);
        return this.addRenderableWidget(b);
    }

    @Override
    protected void init() {
        sliders.clear();
        MixerConfig c = MixerConfig.get();
        int w = Math.min(this.width - 16, 300);
        pxL = (this.width - w) / 2;
        pxR = pxL + w;
        pyT = Math.max(8, (this.height - 250) / 2);
        pyB = pyT + 250;
        sx = pxL + 14;
        sw = w - 28;
        int y = pyT + 40;
        hit(sx, y, sw, 18, () -> { c.sparkEnabled = !c.sparkEnabled; c.save(); });
        hit(sx, y + 22, sw, 18, () -> { c.sparkLeft = !c.sparkLeft; c.save(); });
        hit(sx, y + 44, sw, 18, () -> { c.sparkAnimations = !c.sparkAnimations; c.save(); });
        int sy = y + 76;
        sliders.add(new Slider("Höhe", -2, 6, () -> c.sparkHeight, v -> c.sparkHeight = v, sy));
        sliders.add(new Slider("Vor / Zurück", -4, 8, () -> c.sparkForward, v -> c.sparkForward = v, sy + 26));
        sliders.add(new Slider("Seitenabstand", 4, 10, () -> c.sparkSide, v -> c.sparkSide = v, sy + 52));
        sliders.add(new Slider("Größe", 0.2, 0.75, () -> c.sparkSize, v -> c.sparkSize = v, sy + 78));
        hit(sx, pyB - 28, 90, 18, () -> {
            c.sparkHeight = 0.24; c.sparkForward = 1.92; c.sparkSide = 5.25; c.sparkSize = 0.4;
            c.sparkLeft = false; c.sparkAnimations = true;
            c.save();
        });
        hit(pxR - 14 - 70, pyB - 28, 70, 18, this::onClose);
    }

    @Override
    public void onClose() {
        MixerConfig.get().save();
        if (this.minecraft != null) this.minecraft.gui.setScreen(parent);
    }

    private void handleMouse(int mx, int my) {
        if (this.minecraft == null) return;
        boolean left = this.minecraft.mouseHandler.isLeftPressed();
        if (!mouseInit) { mouseInit = true; wasLeft = left; return; }
        boolean press = left && !wasLeft;
        wasLeft = left;
        if (press) {
            for (int i = 0; i < sliders.size(); i++) {
                Slider s = sliders.get(i);
                if (mx >= sx && mx < sx + sw && my >= s.y() + 8 && my < s.y() + 20) dragging = i;
            }
        }
        if (!left) {
            if (dragging >= 0) MixerConfig.get().save();
            dragging = -1;
        }
        if (dragging >= 0) {
            Slider s = sliders.get(dragging);
            double t = Math.max(0, Math.min(1, (mx - sx) / (double) (sw - 1)));
            s.set().accept(Math.round((s.min() + (s.max() - s.min()) * t) * 100.0) / 100.0);
        }
    }

    private void txt(GuiGraphicsExtractor ctx, String s, int x, int y, int color) {
        ctx.text(this.font, MonoFont.text(s), x, y, color, false);
    }

    private void toggle(GuiGraphicsExtractor ctx, int y, String label, String value, boolean on) {
        Fx.panel(ctx, sx, y, sw, 18, on ? Theme.accent() : Theme.button(), Theme.border(), 4);
        txt(ctx, label, sx + 8, y + 5, on ? Theme.onAccent() : Theme.text());
        int vw = this.font.width(MonoFont.text(value));
        txt(ctx, value, sx + sw - vw - 8, y + 5, on ? Theme.onAccent() : Theme.muted());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor ctx, int mx, int my, float delta) {
        handleMouse(mx, my);
        Theme.update();
        super.extractRenderState(ctx, mx, my, delta);
        MixerConfig c = MixerConfig.get();
        ctx.fill(0, 0, this.width, this.height, Theme.scrim());
        ctx.fill(pxL, pyT, pxR, pyB, Theme.bg());
        ctx.fill(pxL, pyT, pxR, pyT + 28, Theme.header());
        ctx.fill(pxL, pyT + 28, pxR, pyT + 30, Theme.accent());
        ctx.fill(pxL + 6, pyT + 8, pxL + 9, pyT + 20, Theme.accent());
        txt(ctx, "COSMETIC  -  FUNKENHASE", pxL + 14, pyT + 10, Theme.text());

        int y = pyT + 40;
        toggle(ctx, y, "Funkenhase", c.sparkEnabled ? "AN" : "AUS", c.sparkEnabled);
        toggle(ctx, y + 22, "Seite", c.sparkLeft ? "links" : "rechts", false);
        toggle(ctx, y + 44, "Animationen", c.sparkAnimations ? "an" : "aus", c.sparkAnimations);

        for (Slider s : sliders) {
            double v = s.get().getAsDouble();
            txt(ctx, s.name(), sx, s.y(), Theme.text());
            String vs = String.format("%.2f", v);
            txt(ctx, vs, sx + sw - this.font.width(MonoFont.text(vs)), s.y(), Theme.muted());
            int ty = s.y() + 13;
            ctx.fill(sx, ty, sx + sw, ty + 3, Theme.border());
            double t = (v - s.min()) / (s.max() - s.min());
            int kx = sx + (int) Math.round(Math.max(0, Math.min(1, t)) * (sw - 1));
            ctx.fill(sx, ty, kx, ty + 3, Theme.accent());
            ctx.fill(kx - 2, ty - 3, kx + 3, ty + 6, Theme.text());
        }

        Fx.panel(ctx, sx, pyB - 28, 90, 18, Theme.button(), Theme.border(), 4);
        txt(ctx, "Zurücksetzen", sx + 8, pyB - 23, Theme.text());
        Fx.panel(ctx, pxR - 14 - 70, pyB - 28, 70, 18, Theme.accent(), Theme.border(), 4);
        txt(ctx, "Fertig", pxR - 14 - 70 + 20, pyB - 23, Theme.onAccent());
        txt(ctx, "Sichtbar in der Außenansicht (F5).", sx, pyB - 52, Theme.muted());
        txt(ctx, "Funkenhase von Luca (MIT).", sx, pyB - 40, Theme.muted());
    }
}
