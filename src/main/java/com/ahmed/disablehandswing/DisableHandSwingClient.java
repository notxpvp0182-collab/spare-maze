package com.ahmed.disablehandswing;

import net.fabricmc.api.ClientModInitializer;

public class DisableHandSwingClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        DisableHandSwingConfig.load();
    }
}
