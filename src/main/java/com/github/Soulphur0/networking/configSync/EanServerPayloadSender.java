package com.github.Soulphur0.networking.configSync;

import com.github.Soulphur0.ElytraAeronautics;
import com.github.Soulphur0.config.EanConfigChange;
import com.github.Soulphur0.config.EanServerSettings;
import com.github.Soulphur0.networking.configChange.EanConfigChangePayload;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

/**
 * Class that holds utility method for networking.<br>
 * <br>
 * Its main purpose is to hold static methods with all necessary sends to the
 * client.<br>
 * <br>
 */
public class EanServerPayloadSender {

    public static void syncAllClientsConfigWithServer(MinecraftServer server) {
        for (ServerPlayerEntity player : PlayerLookup.all(server)) {
            syncClientConfigWithServer(player);
        }
    }

    public static void syncClientConfigWithServer(ServerPlayerEntity player) {
        if (ServerPlayNetworking.canSend(player, ElytraAeronautics.CONFIG_FULL_SYNC_PAYLOAD_ID)) {
            ServerPlayNetworking.send(player, new EanConfigSyncPayload(new EanServerSettings()));
        }
    }

    // ? Send config written in command to the client.
    // ¿ Since the config command is server side, it is needed to send a packet to
    // the client in order to update client-related configuration.
    // ¿ A whole custom packet is not needed because client config will always only
    // need to get one value read, while server config needs all values to be read
    // at once when joining a server.
    public static void sendClientConfig(ServerPlayerEntity user, EanConfigChange setting) {
        if (user.getEntityWorld().isClient()) return;

        // + Write server settings into custom packet.
        // PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
        // EanClientSettingsPacketSerializer.write(buf, new
        // EanClientSettingsPacket(setting));

        // + Send packet to the client.
        ServerPlayNetworking.send(user, new EanConfigChangePayload(setting));
    }
}