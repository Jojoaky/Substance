package jojoaky.substance;

import com.mojang.serialization.Codec;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/** Sends a one-time disclaimer to each player shortly after their first join. */
public final class WelcomeHandler {
    private static final int WELCOME_DELAY_TICKS = 60;
    private static final Map<UUID, Integer> PENDING_MESSAGES = new HashMap<>();

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, Substance.MOD_ID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> SEEN_WELCOME =
            ATTACHMENT_TYPES.register("seen_welcome", () -> AttachmentType.builder(() -> false)
                    .serialize(Codec.BOOL)
                    .copyOnDeath()
                    .build());

    private WelcomeHandler() {
    }

    public static void register(IEventBus modEventBus) {
        ATTACHMENT_TYPES.register(modEventBus);
        NeoForge.EVENT_BUS.addListener(WelcomeHandler::onPlayerJoin);
        NeoForge.EVENT_BUS.addListener(WelcomeHandler::onServerTick);
    }

    private static void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && !player.getData(SEEN_WELCOME)) {
            player.setData(SEEN_WELCOME, true);
            PENDING_MESSAGES.put(player.getUUID(), WELCOME_DELAY_TICKS);
        }
    }

    private static void onServerTick(ServerTickEvent.Post event) {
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
}
