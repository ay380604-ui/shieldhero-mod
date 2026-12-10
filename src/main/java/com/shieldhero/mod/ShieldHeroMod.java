package com.shieldhero.mod;

import com.mojang.logging.LogUtils;
import com.shieldhero.mod.item.HeroShieldItem;
import com.shieldhero.mod.item.HeroShieldItem.ShieldVariant;
import com.shieldhero.mod.network.ModNetwork;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.slf4j.Logger;

@Mod(ShieldHeroMod.MODID)
public class ShieldHeroMod {
    public static final String MODID = "shieldhero";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MODID);

    public static final RegistryObject<Item> NORMAL_SHIELD = ITEMS.register("normal_shield",
            () -> new HeroShieldItem(ShieldVariant.NORMAL));
    public static final RegistryObject<Item> RED_DEVIL_SHIELD = ITEMS.register("red_devil_shield",
            () -> new HeroShieldItem(ShieldVariant.RED_DEVIL));
    public static final RegistryObject<Item> COMPASSION_SHIELD = ITEMS.register("compassion_shield",
            () -> new HeroShieldItem(ShieldVariant.COMPASSION));
    public static final RegistryObject<Item> DARK_GREEN_SHIELD = ITEMS.register("dark_green_shield",
            () -> new HeroShieldItem(ShieldVariant.DARK_GREEN));
    public static final RegistryObject<Item> SOUL_EATER_SHIELD = ITEMS.register("soul_eater_shield",
            () -> new HeroShieldItem(ShieldVariant.SOUL_EATER));

    public ShieldHeroMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(modEventBus);
        modEventBus.addListener(this::commonSetup);
        MinecraftForge.EVENT_BUS.register(this);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(ModNetwork::register);
        LOGGER.info("Shield Hero Mod initialized!");
    }
}
