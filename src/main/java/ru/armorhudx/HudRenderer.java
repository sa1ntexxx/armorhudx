package ru.armorhudx;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

public final class HudRenderer {
    private static final EquipmentSlot[] SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    public static List<ItemStack> collect(Player p, boolean preview) {
        List<ItemStack> list = new ArrayList<>();
        for (EquipmentSlot s : SLOTS) add(list, p.getItemBySlot(s));
        if (HudConfig.SHOW_HAND.get()) add(list, p.getMainHandItem());
        if (list.isEmpty() && preview) {
            list.add(sample(Items.DIAMOND_HELMET, 120));
            list.add(sample(Items.DIAMOND_CHESTPLATE, 400));
            list.add(sample(Items.DIAMOND_LEGGINGS, 50));
            list.add(sample(Items.DIAMOND_BOOTS, 380));
        }
        return list;
    }

    private static ItemStack sample(net.minecraft.world.item.Item item, int damage) {
        ItemStack st = new ItemStack(item);
        st.setDamageValue(damage);
        return st;
    }

    private static void add(List<ItemStack> list, ItemStack s) {
        if (s.isEmpty() || !s.isDamageableItem()) return;
        if (HudConfig.HIDE_UNDAMAGED.get() && s.getDamageValue() == 0) return;
        list.add(s);
    }

    private static String text(ItemStack s) {
        int max = s.getMaxDamage();
        int left = max - s.getDamageValue();
        return switch (HudConfig.TEXT_MODE.get()) {
            case NONE -> null;
            case NUMBER -> String.valueOf(left);
            case PERCENT -> Math.round(left * 100f / max) + "%";
        };
    }

    /** {ширина, высота, ширина колонки, макс. ширина текста} без учёта масштаба */
    private static int[] size(Font font, List<ItemStack> list) {
        int n = list.size();
        boolean hasText = HudConfig.TEXT_MODE.get() != HudConfig.TextMode.NONE;
        int maxText = 0;
        if (hasText) {
            for (ItemStack s : list) maxText = Math.max(maxText, font.width(text(s)));
        }
        if (HudConfig.VERTICAL.get()) {
            int w = 16 + (hasText ? 3 + maxText : 0);
            int h = n * 18 - 2;
            return new int[]{w, h, 18, maxText};
        } else {
            int col = hasText ? Math.max(18, maxText + 2) : 18;
            int w = n * col - 2;
            int h = 16 + (hasText ? 10 : 0);
            return new int[]{w, h, col, maxText};
        }
    }

    /** {x, y, ширина, высота} на экране (с учётом масштаба, внутри границ экрана) */
    public static int[] bounds(Minecraft mc, List<ItemStack> list) {
        int[] sz = size(mc.font, list);
        float s = HudConfig.SCALE.get().floatValue();
        int w = Math.round(sz[0] * s);
        int h = Math.round(sz[1] * s);
        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();
        int x = Math.max(0, Math.min(HudConfig.X.get(), Math.max(0, sw - w)));
        int y = Math.max(0, Math.min(HudConfig.Y.get(), Math.max(0, sh - h)));
        return new int[]{x, y, w, h};
    }

    public static void render(GuiGraphics g, Minecraft mc, boolean preview) {
        Player p = mc.player;
        if (p == null) return;
        List<ItemStack> list = collect(p, preview);
        if (list.isEmpty()) return;

        Font font = mc.font;
        int[] sz = size(font, list);
        int[] b = bounds(mc, list);
        float s = HudConfig.SCALE.get().floatValue();
        boolean vertical = HudConfig.VERTICAL.get();
        int col = sz[2];

        PoseStack pose = g.pose();
        pose.pushPose();
        pose.translate(b[0], b[1], 0);
        pose.scale(s, s, 1f);

        for (int i = 0; i < list.size(); i++) {
            ItemStack st = list.get(i);
            int ix = vertical ? 0 : i * col;
            int iy = vertical ? i * 18 : 0;

            g.renderItem(st, ix, iy);
            if (HudConfig.SHOW_BAR.get()) g.renderItemDecorations(font, st, ix, iy);

            String t = text(st);
            if (t != null) {
                int color = HudConfig.COLOR_TEXT.get() ? (0xFF000000 | st.getBarColor()) : 0xFFFFFFFF;
                if (vertical) {
                    g.drawString(font, t, ix + 19, iy + 4, color, true);
                } else {
                    g.drawString(font, t, ix + (col - 2 - font.width(t)) / 2, iy + 17, color, true);
                }
            }
        }
        pose.popPose();
    }

    private HudRenderer() {}
}
