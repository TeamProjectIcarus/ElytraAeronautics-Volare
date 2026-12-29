package com.github.Soulphur0;

import com.github.Soulphur0.config.singletons.CloudConfig;
import com.github.Soulphur0.config.singletons.FlightConfig;
import com.github.Soulphur0.networking.configChange.EanConfigChangeClientPayloadHandler;
import com.github.Soulphur0.networking.configSync.EanConfigSyncClientPayloadHandler;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;

@Environment(EnvType.CLIENT)
public class ElytraAeronauticsClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(ElytraAeronautics.CONFIG_FULL_SYNC_PAYLOAD_ID,
                new EanConfigChangeClientPayloadHandler());
        ClientPlayNetworking.registerGlobalReceiver(ElytraAeronautics.CONFIG_CHANGE_PAYLOAD_ID,
                new EanConfigSyncClientPayloadHandler());

        // Discard temporary server overrides before opening the local settings again.
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> FlightConfig.readFromDisk());
        CloudConfig.readFromDisk();
    }
}
