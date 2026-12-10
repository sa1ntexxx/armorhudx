package ru.armorhudx;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.ForgeConfigSpec;

import java.util.List;

public class HudEditScreen extends Screen {
    private boolean dragging;
    private int grabX, grabY;

    public HudEditScreen() {
        super(Component.literal("Armor HUD"));
    }

    @Override
    protected void init() {
        int bw = 124, bh = 20;
        int cx = this.width / 2;
        int x1 = cx - bw - bw / 2 - 4, x2 = cx - bw / 2, x3 = cx + bw / 2 + 4;
        int y0 = this.height - 92;

        addToggle("HUD", HudConfig.ENABLED, x1, y0);
        addToggle("Полоска", HudConfig.SHOW_BAR, x2, y0);
        addToggle("Цвет текста", HudConfig.COLOR_TEXT, x3, y0);

        addRenderableWidget(Button.builder(layoutLabel(), b -> {
            HudConfig.VERTICAL.set(!HudConfig.VERTICAL.get());
            HudConfig.SPEC.save();
            b.setMessage(layoutLabel());
        }).bounds(x1, y0 + 22, bw, bh).build());

        addRenderableWidget(Button.builder(textLabel(), b -> {
            HudConfig.TextMode[] v = HudConfig.TextMode.values();
            HudConfig.TextMode next = v[(HudConfig.TEXT_MODE.get().ordinal() + 1) % v.length];
            HudConfig.TEXT_MODE.set(next);
            HudConfig.SPEC.save();
            b.setMessage(textLabel());
        }).bounds(x2, y0 + 22, bw, bh).build());

        addToggle("Скрыть целую", HudConfig.HIDE_UNDAMAGED, x3, y0 + 22);

        addToggle("Предмет в руке", HudConfig.SHOW_HAND, x1, y0 + 44);

        addRenderableWidget(Button.builder(Component.literal("Сбросить"), b -> {
            HudConfig.reset();
            rebuildWidgets();
        }).bounds(x2, y0 + 44, bw, bh).build());

        addRenderableWidget(Button.builder(Component.literal("Готово"), b -> onClose())
                .bounds(x3, y0 + 44, bw, bh).build());
    }

    private void addToggle(String name, ForgeConfigSpec.BooleanValue v, int x, int y) {
        addRenderableWidget(Button.builder(label(name, v.get()), b -> {
            v.set(!v.get());
            HudConfig.SPEC.save();
            b.setMessage(label(name, v.get()));
        }).bounds(x, y, 124, 20).build());
    }

    private static Component label(String name, boolean on) {
        return Component.literal(name + ": " + (on ? "Вкл" : "Выкл"));
    }

    private static Component layoutLabel() {
        return Component.literal("Раскладка: " + (HudConfig.VERTICAL.get() ? "столбик" : "строка"));
    }

    private static Component textLabel() {
        String n = switch (HudConfig.TEXT_MODE.get()) {
            case NONE -> "нет";
            case NUMBER -> "число";
            case PERCENT -> "проценты";
        };
        return Component.literal("Текст: " + n);
    }

    private int[] currentBounds() {
        List<ItemStack> list = HudRenderer.collect(minecraft.player, true);
        return HudRenderer.bounds(minecraft, list);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        g.fill(0, 0, this.width, this.height, 0x66000000);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        g.drawCenteredString(font, "Перетаскивайте HUD мышью. Колесо мыши — размер.", this.width / 2, 8, 0xFFFFFFFF);

        if (minecraft.player == null) return;
        HudRenderer.render(g, minecraft, true);
        int[] b = currentBounds();
        g.renderOutline(b[0] - 2, b[1] - 2, b[2] + 4, b[3] + 4, dragging ? 0xFF55FF55 : 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (super.mouseClicked(mx, my, button)) return true;
        if (button == 0 && minecraft.player != null) {
            int[] b = currentBounds();
            if (mx >= b[0] - 2 && mx <= b[0] + b[2] + 2 && my >= b[1] - 2 && my <= b[1] + b[3] + 2) {
                dragging = true;
                grabX = (int) mx - b[0];
                grabY = (int) my - b[1];
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging) {
            int[] b = currentBounds();
            int nx = Math.max(0, Math.min((int) mx - grabX, this.width - b[2]));
            int ny = Math.max(0, Math.min((int) my - grabY, this.height - b[3]));
            HudConfig.X.set(nx);
            HudConfig.Y.set(ny);
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        if (dragging) {
            dragging = false;
            HudConfig.SPEC.save();
            return true;
        }
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double scrollX, double scrollY) {
        double s = HudConfig.SCALE.get() + (scrollY > 0 ? 0.1 : -0.1);
        s = Math.max(0.5, Math.min(4.0, Math.round(s * 10) / 10.0));
        HudConfig.SCALE.set(s);
        HudConfig.SPEC.save();
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
