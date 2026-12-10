package ru.armorhudx;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(ArmorHudMod.MODID)
public class ArmorHudMod {
    public static final String MODID = "armorhudx";

    public ArmorHudMod() {
        // Мод только клиентский: на сервере ничего не делаем.
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ClientInit.init();
        }
    }
}
