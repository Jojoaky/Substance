package jojoaky.substance.config;

import jojoaky.substance.Config;
import jojoaky.substance.Substance;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import java.util.function.Consumer;

public final class ConfigSync {
    private static volatile Consumer<GameplayConfig> clientHandler = config -> {};

    private ConfigSync() {}

    public record Payload(GameplayConfig gameplayConfig) implements CustomPacketPayload {
        public static final Type<Payload> TYPE = new Type<>(Substance.resource("gameplay_config"));
        public static final StreamCodec<FriendlyByteBuf, Payload> CODEC = StreamCodec.of(
                (buffer, payload) -> payload.gameplayConfig().write(buffer),
                buffer -> new Payload(GameplayConfig.read(buffer)));

        @Override
        public Type<Payload> type() {
            return TYPE;
        }
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(Payload.TYPE, Payload.CODEC,
                (payload, context) -> clientHandler.accept(payload.gameplayConfig()));
    }

    public static void setClientHandler(Consumer<GameplayConfig> handler) {
        clientHandler = handler;
    }

    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) send(player);
    }

    public static void broadcast(MinecraftServer server) {
        for (ServerLevel level : server.getAllLevels()) {
            for (var entity : level.getAllEntities()) {
                if (entity instanceof LivingEntity livingEntity) {
                    refreshActiveConfigDependentEffects(livingEntity);
                }
            }
        }
        server.getPlayerList().getPlayers().forEach(ConfigSync::send);
    }

    private static void send(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new Payload(GameplayConfig.from(Config.get())));
    }

    private static void refreshActiveConfigDependentEffects(LivingEntity entity) {
        entity.getActiveEffects().forEach(effect -> {
            if (effect.getEffect().value() instanceof ConfigDependentEffect dependent) {
                dependent.refreshAfterConfigChange(entity, effect.getAmplifier());
            }
        });
    }
}
