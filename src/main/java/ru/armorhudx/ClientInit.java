package ru.armorhudx;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.lwjgl.glfw.GLFW;

public final class ClientInit {
    public static final KeyMapping OPEN = new KeyMapping(
            "key.armorhudx.open", GLFW.GLFW_KEY_RIGHT_SHIFT, "key.categories.armorhudx");

    public static void init() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, HudConfig.SPEC);
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        modBus.addListener(ClientInit::registerKeys);
        MinecraftForge.EVENT_BUS.addListener(ClientInit::onRender);
        MinecraftForge.EVENT_BUS.addListener(ClientInit::onKey);
    }

    private static void registerKeys(RegisterKeyMappingsEvent e) {
        e.register(OPEN);
    }

    private static void onRender(RenderGuiEvent.Post e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        if (!HudConfig.ENABLED.get()) return;
        if (mc.screen instanceof HudEditScreen) return;
        HudRenderer.render(e.getGuiGraphics(), mc, false);
    }

    private static void onKey(InputEvent.Key e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) return;
        if (e.getAction() == GLFW.GLFW_PRESS && OPEN.matches(e.getKey(), e.getScanCode())) {
            mc.setScreen(new HudEditScreen());
        }
    }

    private ClientInit() {}
}
