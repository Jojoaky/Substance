package jojoaky.substance.register;

import jojoaky.substance.Substance;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(Registries.SOUND_EVENT, Substance.MOD_ID);

    public static final DeferredHolder<SoundEvent, SoundEvent> HALLUCINATION_AMBIENT = register("effect.hallucination.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> DREAD_AMBIENT = register("effect.dread.ambient");

    private ModSounds() {
    }

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(Substance.resource(name)));
    }

    public static void register(IEventBus modEventBus) {
        SOUND_EVENTS.register(modEventBus);
    }
}
