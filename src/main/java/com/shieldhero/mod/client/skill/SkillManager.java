package com.shieldhero.mod.client.skill;

import com.shieldhero.mod.item.HeroShieldItem;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class SkillManager {
    private static final Map<UUID, Map<SkillType, Long>> COOLDOWNS = new HashMap<>();
    private static final long COOLDOWN_MS = 4000L;

    public static void triggerSkill(ServerPlayer player, String skillId) {
        if (player == null || skillId == null) return;
        try {
            SkillType skill = SkillType.valueOf(skillId.trim().toUpperCase());
            activateSkill(player, skill);
        } catch (IllegalArgumentException e) {
            player.sendSystemMessage(Component.literal("Unknown skill: " + skillId));
        }
    }

    public static void activateSkill(ServerPlayer player, SkillType skill) {
        HeroShieldItem.ShieldVariant equipped = HeroShieldItem.getEquippedShield(player);
        if (equipped == null) {
            player.sendSystemMessage(Component.literal("Equip a Shield Hero shield first!"));
            return;
        }

        long now = System.currentTimeMillis();
        Map<SkillType, Long> playerMap = COOLDOWNS.computeIfAbsent(player.getUUID(), k -> new HashMap<>());
        long lastUsed = playerMap.getOrDefault(skill, 0L);

        if (now - lastUsed < COOLDOWN_MS) {
            long leftSec = ((COOLDOWN_MS - (now - lastUsed)) / 1000L) + 1L;
            player.sendSystemMessage(Component.literal(skill.getDisplayName() + " cooldown: " + leftSec + "s"));
            return;
        }

        playerMap.put(skill, now);
        executeEffect(player, equipped, skill);
    }

    private static void executeEffect(ServerPlayer player, HeroShieldItem.ShieldVariant shield, SkillType skill) {
        if (!(player.level() instanceof ServerLevel serverLevel)) return;

        AABB area = player.getBoundingBox().inflate(5.0D);
        List<LivingEntity> targets = serverLevel.getEntitiesOfClass(
                LivingEntity.class,
                area,
                entity -> entity != player && entity.isAlive()
        );

        switch (skill) {
            case SKILL_A -> {
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 120, 1));
                serverLevel.sendParticles(ParticleTypes.ENCHANT, player.getX(), player.getY() + 1.0, player.getZ(), 25, 1.0, 1.0, 1.0, 0.1);
                for (LivingEntity target : targets) {
                    target.hurt(player.damageSources().playerAttack(player), 6.0F);
                    target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1));
                }
            }
            case SKILL_B -> {
                serverLevel.sendParticles(ParticleTypes.FLAME, player.getX(), player.getY() + 1.0, player.getZ(), 30, 1.5, 0.8, 1.5, 0.08);
                for (LivingEntity target : targets) {
                    target.hurt(player.damageSources().playerAttack(player), 8.0F);
                    target.setSecondsOnFire(3);
                }
            }
            case SKILL_C -> {
                player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 160, 1));
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1));
                serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getY() + 1.2, player.getZ(), 20, 1.0, 1.0, 1.0, 0.05);
            }
            case SKILL_D -> {
                serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, player.getX(), player.getY() + 1.0, player.getZ(), 35, 1.5, 1.0, 1.5, 0.1);
                for (LivingEntity target : targets) {
                    target.hurt(player.damageSources().magic(), 9.0F);
                    target.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 1));
                }
            }
        }

        player.sendSystemMessage(Component.literal("[" + shield.title + "] Used " + skill.getDisplayName()));
    }
}
