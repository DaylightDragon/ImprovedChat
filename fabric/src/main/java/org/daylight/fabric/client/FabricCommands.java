package org.daylight.fabric.client;

import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.Minecraft;
import org.daylight.improvedchat.common.data.TemporaryData;


public class FabricCommands {
    public static void init() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, context) -> {
            dispatcher.register(ClientCommandManager.literal("improvedchat")
                    .executes(commandContext -> openConfigScreen())
            );
        });
    }

    private static int openConfigScreen() {
        Minecraft client = Minecraft.getInstance();

//        Minecraft.getInstance().execute(() -> {
//            System.out.println("Before: " + Minecraft.getInstance().screen);
//            if(Minecraft.getInstance().screen != null) Minecraft.getInstance().screen.onClose();
//            Minecraft.getInstance().setScreen(new ConfirmScreen(
//                    confirmed -> Minecraft.getInstance().setScreen(null),
//                    Component.literal("Test"),
//                    Component.literal("Works")
//            ));
//
//            System.out.println("After: " + Minecraft.getInstance().screen);
//        });

        TemporaryData.SHOULD_OPEN_CONFIG = true;

        return 0;
    }
}
