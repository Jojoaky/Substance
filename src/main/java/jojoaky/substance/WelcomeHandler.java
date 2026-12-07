package jojoaky.substance;

import com.mojang.serialization.Codec;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public final class WelcomeHandler {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, Substance.MOD_ID);
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> SEEN_WELCOME =
            ATTACHMENTS.register("seen_welcome", () -> AttachmentType.builder(() -> false)
                    .serialize(Codec.BOOL).copyOnDeath().build());

    private static final int WELCOME_DELAY_TICKS = 60;
    private static final Map<UUID, Integer> PENDING_MESSAGES = new HashMap<>();

    private WelcomeHandler() {}

    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && !player.getData(SEEN_WELCOME)) {
            player.setData(SEEN_WELCOME, true);
            PENDING_MESSAGES.put(player.getUUID(), WELCOME_DELAY_TICKS);
        }
    }

    public static void onEndServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        Iterator<Map.Entry<UUID, Integer>> iterator = PENDING_MESSAGES.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, Integer> entry = iterator.next();
            int ticksRemaining = entry.getValue() - 1;
            if (ticksRemaining > 0) {
                entry.setValue(ticksRemaining);
                continue;
            }

            ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
            if (player != null) {
                player.sendSystemMessage(Component.translatable("message.substance.welcome"));
            }
            iterator.remove();
        }
    }

    public static void onServerStopped(ServerStoppedEvent event) {
        PENDING_MESSAGES.clear();
    }
}