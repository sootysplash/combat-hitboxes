package me.sootysplash.box;

import net.minecraft.client.Minecraft;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Main {
    public static Minecraft mc = Minecraft.getInstance();
    public static final Logger LOGGER = LoggerFactory.getLogger("CombatHitboxes");
    public static float lineWidth = 2.5F;

    public static float getVanillaWidth() {
        return Math.max(2.5f, (float)mc.getWindow().getScreenWidth() / 1920.0f * 2.5f);
    }
}