package com.ahmed.sparemaze;

import com.ahmed.sparemaze.gui.SpareMazeScreen;
import com.mojang.brigadier.CommandDispatcher;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.MinecraftClient;

/** Client-side commands that open the Spare Maze settings screen. */
public final class SpareMazeCommand {
    private static final String[] NAMES = {"sm", "sp", "sparemaze", "sparemace"};

    private SpareMazeCommand() {}

    public static void register(CommandDispatcher<FabricClientCommandSource> dispatcher) {
        for (String name : NAMES) {
            dispatcher.register(ClientCommandManager.literal(name).executes(context -> {
                MinecraftClient client = MinecraftClient.getInstance();
                // Queued so it runs after the chat screen has closed itself.
                client.send(() -> client.setScreen(new SpareMazeScreen(null)));
                return 1;
            }));
        }
    }
}
