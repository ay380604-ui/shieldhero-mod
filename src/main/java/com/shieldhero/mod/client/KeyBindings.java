package com.shieldhero.mod.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.shieldhero.mod.network.ModNetwork;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = "shieldhero", bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class KeyBindings {

    public static final String CATEGORY = "key.categories.shieldhero";

    public static final KeyMapping PRISON_SHIELD_KEY = new KeyMapping(
            "key.shieldhero.prison_shield",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_R,
            CATEGORY
    );

    public static final KeyMapping AIR_STRIKE_SHIELD_KEY = new KeyMapping(
            "key.shieldhero.air_strike_shield",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_G,
            CATEGORY
    );

    public static final KeyMapping CHANGE_SHIELD_KEY = new KeyMapping(
            "key.shieldhero.change_shield",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_V,
            CATEGORY
    );

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(PRISON_SHIELD_KEY);
        event.register(AIR_STRIKE_SHIELD_KEY);
        event.register(CHANGE_SHIELD_KEY);
    }

    @Mod.EventBusSubscriber(modid = "shieldhero", bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
    public static class ClientForgeEvents {
        @SubscribeEvent
        public static void onKeyInput(InputEvent.Key event) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.screen != null) return;

            if (PRISON_SHIELD_KEY.consumeClick()) {
                ModNetwork.sendSkillTrigger("prison_shield");
            }
            if (AIR_STRIKE_SHIELD_KEY.consumeClick()) {
                ModNetwork.sendSkillTrigger("air_strike_shield");
            }
            if (CHANGE_SHIELD_KEY.consumeClick()) {
                ModNetwork.sendSkillTrigger("change_shield");
            }
        }
    }
}
