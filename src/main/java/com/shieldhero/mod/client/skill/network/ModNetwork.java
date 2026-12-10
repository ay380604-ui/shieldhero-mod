package com.shieldhero.mod.network;

import com.shieldhero.mod.client.skill.SkillManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.Supplier;

public class ModNetwork {

    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            ResourceLocation.fromNamespaceAndPath("shieldhero", "main_channel"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    private static int packetId = 0;

    private static int id() {
        return packetId++;
    }

    public static void register() {
        CHANNEL.messageBuilder(SkillTriggerPacket.class, id(), NetworkDirection.PLAY_TO_SERVER)
                .encoder(SkillTriggerPacket::encode)
                .decoder(SkillTriggerPacket::decode)
                .consumerMainThread(SkillTriggerPacket::handle)
                .add();
    }

    public static void sendSkillTrigger(String skillId) {
        CHANNEL.sendToServer(new SkillTriggerPacket(skillId));
    }

    public static class SkillTriggerPacket {
        private final String skillId;

        public SkillTriggerPacket(String skillId) {
            this.skillId = skillId;
        }

        public static void encode(SkillTriggerPacket msg, FriendlyByteBuf buf) {
            buf.writeUtf(msg.skillId);
        }

        public static SkillTriggerPacket decode(FriendlyByteBuf buf) {
            return new SkillTriggerPacket(buf.readUtf());
        }

        public static void handle(SkillTriggerPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
            NetworkEvent.Context ctx = ctxSupplier.get();
            ctx.enqueueWork(() -> {
                ServerPlayer player = ctx.getSender();
                if (player != null) {
                    SkillManager.triggerSkill(player, msg.skillId);
                }
            });
            ctx.setPacketHandled(true);
        }
    }
}
