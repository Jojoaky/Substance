package jojoaky.substance.register;

import jojoaky.substance.Substance;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> REGISTRY =
            DeferredRegister.create(Registries.SOUND_EVENT, Substance.MOD_ID);

    public static final DeferredHolder<SoundEvent, SoundEvent> HALLUCINATION_AMBIENT =
            REGISTRY.register("effect.hallucination.ambient", SoundEvent::createVariableRangeEvent);
    public static final DeferredHolder<SoundEvent, SoundEvent> DREAD_AMBIENT =
            REGISTRY.register("effect.dread.ambient", SoundEvent::createVariableRangeEvent);

    private ModSounds() {}
}