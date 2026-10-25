package jojoaky.substance.register;

import jojoaky.substance.Substance;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Normal, extended and strong potions for every Substance effect, plus their brewing recipes. */
public final class ModPotions {
    public static final DeferredRegister<Potion> POTIONS = DeferredRegister.create(Registries.POTION, Substance.MOD_ID);

    public static final int BASE_DURATION = 600;
    public static final int LONG_DURATION = 1800;
    public static final int STRONG_DURATION = 300;
    public static final int STRONG_AMPLIFIER = 1;

    public record PotionSet(
            Holder<MobEffect> effect,
            Supplier<? extends ItemLike> ingredient,
            DeferredHolder<Potion, Potion> basePotion,
            DeferredHolder<Potion, Potion> longPotion,
            DeferredHolder<Potion, Potion> strongPotion
    ) {}

    private static final List<PotionSet> POTION_SETS = new ArrayList<>();
    public static final List<PotionSet> ALL_POTIONS = Collections.unmodifiableList(POTION_SETS);

    public static final PotionSet HAZE = registerPotionSet("haze", ModEffects.HAZE, () -> Items.FERMENTED_SPIDER_EYE);
    public static final PotionSet WARP = registerPotionSet("warp", ModEffects.WARP, ModItems.CYANIDE);
    public static final PotionSet DREAD = registerPotionSet("dread", ModEffects.DREAD, () -> Items.SCULK);
    public static final PotionSet KEEN = registerPotionSet("keen", ModEffects.KEEN, ModItems.DRIED_TOBACCO_LEAF);
    public static final PotionSet RELAXATION = registerPotionSet("relaxation", ModEffects.RELAXATION, ModItems.HERB_BUD);
    public static final PotionSet SURGE = registerPotionSet("surge", ModEffects.SURGE, ModItems.WHITE_CRYSTALS);
    public static final PotionSet HALLUCINATION = registerPotionSet("hallucination", ModEffects.HALLUCINATION, () -> Items.RED_MUSHROOM);

    private ModPotions() {
    }

    public static void register(IEventBus modEventBus) {
        POTIONS.register(modEventBus);
        NeoForge.EVENT_BUS.addListener(ModPotions::registerBrewingRecipes);
    }

    /** Adds the base potion of every set, as master did for its creative tab. */
    public static void addToCreativeTab(Consumer<ItemStack> output) {
        for (PotionSet set : ALL_POTIONS) {
            output.accept(PotionContents.createItemStack(Items.POTION, set.basePotion()));
        }
    }

    private static void registerBrewingRecipes(RegisterBrewingRecipesEvent event) {
        addMixes(event.getBuilder());
    }

    static void addMixes(PotionBrewing.Builder builder) {
        for (PotionSet set : ALL_POTIONS) {
            Item ingredient = set.ingredient().get().asItem();
            builder.addMix(Potions.AWKWARD, ingredient, set.basePotion());
            builder.addMix(set.basePotion(), Items.REDSTONE, set.longPotion());
            builder.addMix(set.basePotion(), Items.GLOWSTONE_DUST, set.strongPotion());
        }
    }

    private static PotionSet registerPotionSet(
            String name,
            Holder<MobEffect> effect,
            Supplier<? extends ItemLike> ingredient
    ) {
        PotionSet set = new PotionSet(
                effect,
                ingredient,
                registerPotion(name, name, effect, BASE_DURATION, 0),
                registerPotion(name, name + "_long", effect, LONG_DURATION, 0),
                registerPotion(name, name + "_strong", effect, STRONG_DURATION, STRONG_AMPLIFIER)
        );
        POTION_SETS.add(set);
        return set;
    }

    private static DeferredHolder<Potion, Potion> registerPotion(
            String effectName,
            String registryName,
            Holder<MobEffect> effect,
            int duration,
            int amplifier
    ) {
        return POTIONS.register(registryName + "_potion",
                () -> new Potion(effectName, new MobEffectInstance(effect, duration, amplifier)));
    }
}
