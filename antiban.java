package com.linkalmighty13.almightysinputs;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ServerInfo;

import java.util.Arrays;
import java.util.List;

public class Antiban {

    // A list of server IPs you want to disable your mod on
    private static final List<String> BLOCKED_SERVERS = Arrays.asList(
        "mineplex.com",
        "hypixel.net",
        "cubecraft.net"
    );

    // This variable will track whether your mod's HUD is allowed to render
    public static boolean isModEnabled = true;

    public static void register() {
        // Listen for when the player successfully joins a server
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            ServerInfo serverData = client.getCurrentServerEntry();
            
            if (serverData != null) {
                String serverAddress = serverData.address.toLowerCase();
                
                // Check if the server address contains any of our blocked keywords
                boolean shouldBlock = BLOCKED_SERVERS.stream().anyMatch(serverAddress::contains);
                
                if (shouldBlock) {
                    isModEnabled = false;
                    // Print a message in your local Minecraft chat to let you know it turned off safely
                    if (client.player != null) {
                        client.player.sendMessage(
                            net.minecraft.text.Text.literal("§c[AlmightyInputs] Blocked server detected! Disabling HUD features safety-switch."), 
                            false
                        );
                    }
                } else {
                    isModEnabled = true;
                }
            } else {
                // If serverData is null, you are probably playing Singleplayer, so keep the mod enabled
                isModEnabled = true;
            }
        });

        // Listen for when the player leaves the server so the mod turns back on for singleplayer
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            isModEnabled = true;
        });
    }
}