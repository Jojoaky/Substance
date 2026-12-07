package jojoaky.substance.client.config;

import jojoaky.substance.Config;
import jojoaky.substance.config.GameplayConfig;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;

public final class ClientConfigSync {
    private ClientConfigSync() {
    }

    public static void apply(GameplayConfig snapshot) {
        // An integrated server shares Config with the client, so keep its settings live.
        if (Minecraft.getInstance().hasSingleplayerServer()) {
            Config.clearSynchronizedGameplay();
        } else {
            Config.setSynchronizedGameplay(snapshot);
        }
    }

    public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        Config.clearSynchronizedGameplay();
    }
}
