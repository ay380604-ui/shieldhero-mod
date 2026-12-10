package com.shieldhero.mod.item;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class HeroShieldItem extends Item {

    public enum ShieldVariant {
        NORMAL("normal", "Normal Shield", Rarity.COMMON),
        RED_DEVIL("red_devil", "Red Devil Shield", Rarity.EPIC),
        COMPASSION("compassion", "Compassion Shield", Rarity.RARE),
        DARK_GREEN("dark_green", "Dark Green Shield", Rarity.RARE),
        SOUL_EATER("soul_eater", "Soul Eater Shield", Rarity.EPIC);

        public final String id;
        public final String title;
        public final Rarity rarity;

        ShieldVariant(String id, String title, Rarity rarity) {
            this.id = id;
            this.title = title;
            this.rarity = rarity;
        }

        public static ShieldVariant byId(String id) {
            for (ShieldVariant v : values()) {
                if (v.id.equalsIgnoreCase(id)) return v;
            }
            return NORMAL;
        }

        public ShieldVariant next() {
            ShieldVariant[] vals = values();
            return vals[(this.ordinal() + 1) % vals.length];
        }
    }

    private final ShieldVariant variant;

    public HeroShieldItem(ShieldVariant variant) {
        super(new Properties().stacksTo(1).rarity(variant.rarity));
        this.variant = variant;
        MinecraftForge.EVENT_BUS.register(new BlockImmunityListener());
    }

    public ShieldVariant getVariant() {
        return variant;
    }

    public static void equipShield(Player player, ShieldVariant variant) {
        player.getPersistentData().putString("ShieldHeroEquipped", variant.id);
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.sendSystemMessage(Component.literal("Equipped: " + variant.title));
        }
    }

    public static ShieldVariant getEquippedShield(Player player) {
        String id = player.getPersistentData().getString("ShieldHeroEquipped");
        if (id == null || id.isEmpty()) return null;
        return ShieldVariant.byId(id);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide) {
            equipShield(player, this.variant);
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("Right-click / Use to equip Shield Hero power"));
        tooltip.add(Component.literal("Press [T] to cycle shields | [A-D] for skills"));
    }

    public static class BlockImmunityListener {
        @SubscribeEvent
        public void onLivingAttack(LivingAttackEvent event) {
            if (!(event.getEntity() instanceof Player player)) return;
            ShieldVariant equipped = getEquippedShield(player);
            if (equipped == ShieldVariant.RED_DEVIL && player.isBlocking()) {
                event.setCanceled(true);
            }
        }
    }
    }
