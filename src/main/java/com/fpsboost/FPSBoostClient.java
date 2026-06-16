package com.fpsboost;

import com.fpsboost.client.FPSBoostConfigScreen;
import com.fpsboost.optimization.client.ClientOptimizationManager;
import com.mojang.brigadier.Command;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class FPSBoostClient implements ClientModInitializer {
    private static KeyBinding configKey;

    @Override
    public void onInitializeClient() {
        ClientOptimizationManager.register();
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("litecorex").executes(context -> {
                    context.getSource().getClient().send(() ->
                            context.getSource().getClient().setScreen(new FPSBoostConfigScreen(null)));
                    return Command.SINGLE_SUCCESS;
                }))
        );

        configKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.litecorex.config",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_O,
                "category.litecorex"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (configKey.wasPressed()) {
                client.setScreen(new FPSBoostConfigScreen(client.currentScreen));
            }
        });
    }
}
