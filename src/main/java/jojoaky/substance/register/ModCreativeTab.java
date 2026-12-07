package jojoaky.substance.register;

import jojoaky.substance.Substance;
import jojoaky.substance.content.flask.ModFlasks;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModCreativeTab {
    public static final DeferredRegister<CreativeModeTab> REGISTRY =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Substance.MOD_ID);
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> SUSPICIOUS_ITEM_GROUP =
            REGISTRY.register("item_group", () -> CreativeModeTab.builder()
                    .icon(() -> ModItems.BLUE_CRYSTALS.toStack())
                    .title(Component.translatable("itemGroup.substance"))
                    .displayItems((parameters, output) -> {
                        ModItems.addToCreativeTab(output);
                        ModFlasks.addToCreativeTab(output);
                        ModFluids.addToCreativeTab(output);
                        ModEffects.addToCreativeTab(output);
                    })
                    .build());
}
