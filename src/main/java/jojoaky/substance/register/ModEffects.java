package jojoaky.substance.register;

import jojoaky.substance.Substance;
import jojoaky.substance.content.effects.KeenEffect;
import jojoaky.substance.content.effects.RelaxationEffect;
import jojoaky.substance.content.effects.SurgeEffect;
import jojoaky.substance.content.effects.VisualMobEffect;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;

import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.alchemy.Potions;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.List;

public class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, Substance.MOD_ID);
    public static final DeferredRegister<Potion> POTIONS = DeferredRegister.create(Registries.POTION, Substance.MOD_ID);

    public record PotionSet(
            Holder<MobEffect> effect,
            Holder<Potion> basePotion,
            Holder<Potion> longPotion,
            Holder<Potion> strongPotion
    ) {}

    // Generic - visual: delayed visuals, fainting
    public static final DeferredHolder<MobEffect, MobEffect> HAZE         = registerEffect("haze",         MobEffectCategory.NEUTRAL,    0xffccddff);
    // Generic - visual: slight hallucinations, effects
    public static final DeferredHolder<MobEffect, MobEffect> WARP         = registerEffect("warp",         MobEffectCategory.NEUTRAL,    0xffaa88ff);

    // Tobacco -> visual: tunnel vision, gray / effect: haste
    public static final DeferredHolder<MobEffect, KeenEffect> KEEN = EFFECTS.register("keen", () -> new KeenEffect(MobEffectCategory.BENEFICIAL, 0xffeecc88)
    );
    // Herbs -> visual: warmth, blur / effect: peace
    public static final DeferredHolder<MobEffect, RelaxationEffect> RELAXATION = EFFECTS.register("relaxation", () -> new RelaxationEffect(MobEffectCategory.BENEFICIAL, 0xffd9c27a)
    );
    // Crystals -> visual: rush / effect: speed?
    public static final DeferredHolder<MobEffect, SurgeEffect> SURGE = EFFECTS.register("surge", () -> new SurgeEffect(MobEffectCategory.BENEFICIAL, 0xffffee44)
    );
    // Shrooms -> visual: fake entities / effect: peace?
    public static final DeferredHolder<MobEffect, MobEffect> HALLUCINATION= registerEffect("hallucination",MobEffectCategory.NEUTRAL,    0xffcc44cc);
    // Shrooms -> visual: dark, horror / effect: ?
    public static final DeferredHolder<MobEffect, MobEffect> DREAD        = registerEffect("dread",        MobEffectCategory.HARMFUL,    0xff223344);

    private static final List<PotionSet> ALL_POTIONS = new ArrayList<>();

    public static final PotionSet HAZE_POTIONS          = registerPotionSet("haze",          HAZE,          600, 1800, 300, 1);
    public static final PotionSet WARP_POTIONS          = registerPotionSet("warp",          WARP,          600, 1800, 300, 1);
    public static final PotionSet DREAD_POTIONS         = registerPotionSet("dread",         DREAD,         600, 1800, 300, 1);
    public static final PotionSet KEEN_POTIONS          = registerPotionSet("keen",          KEEN,          600, 1800, 300, 1);
    public static final PotionSet RELAXATION_POTIONS    = registerPotionSet("relaxation",    RELAXATION,    600, 1800, 300, 1);
    public static final PotionSet SURGE_POTIONS         = registerPotionSet("surge",         SURGE,         600, 1800, 300, 1);
    public static final PotionSet HALLUCINATION_POTIONS = registerPotionSet("hallucination", HALLUCINATION, 600, 1800, 300, 1);

    private static DeferredHolder<MobEffect, MobEffect> registerEffect(String name, MobEffectCategory category, int color) {
        return EFFECTS.register(name, () -> new VisualMobEffect(category, color));
    }

    private static PotionSet registerPotionSet(
            String   name,
            Holder<MobEffect> effect,
            int      baseDuration,
            int      longDuration,
            int      strongDuration,
            int      strongAmplifier
    ) {
        Holder<Potion> basePotion   = registerPotion(name, name,           effect, baseDuration,   0);
        Holder<Potion> longPotion   = registerPotion(name, name + "_long", effect, longDuration,   0);
        Holder<Potion> strongPotion = registerPotion(name, name + "_strong", effect, strongDuration, strongAmplifier);

        PotionSet set = new PotionSet(effect, basePotion, longPotion, strongPotion);
        ALL_POTIONS.add(set);
        return set;
    }

    private static Holder<Potion> registerPotion(String effectName, String registryName,
                                                  Holder<MobEffect> effect, int duration, int amplifier) {
        return POTIONS.register(registryName + "_potion",
                () -> new Potion(effectName, new MobEffectInstance(effect, duration, amplifier)));
    }

    static void addToCreativeTab(CreativeModeTab.Output output) {
        for (PotionSet set : ALL_POTIONS) {
            output.accept(PotionContents.createItemStack(Items.POTION, set.basePotion()));
        }
    }

    public static void registerBrewingRecipes(RegisterBrewingRecipesEvent event) {
        PotionBrewing.Builder builder = event.getBuilder();
        registerBrewingRecipes(builder, HAZE_POTIONS,          Items.FERMENTED_SPIDER_EYE);
        registerBrewingRecipes(builder, WARP_POTIONS,          ModItems.CYANIDE.get());
        registerBrewingRecipes(builder, DREAD_POTIONS,         Items.SCULK);
        registerBrewingRecipes(builder, KEEN_POTIONS,          ModItems.DRIED_TOBACCO_LEAF.get());
        registerBrewingRecipes(builder, RELAXATION_POTIONS,    ModItems.HERB_BUD.get());
        registerBrewingRecipes(builder, SURGE_POTIONS,         ModItems.WHITE_CRYSTALS.get());
        registerBrewingRecipes(builder, HALLUCINATION_POTIONS, Items.RED_MUSHROOM);
    }

    private static void registerBrewingRecipes(PotionBrewing.Builder builder, PotionSet set, Item baseIngredient) {
        builder.addMix(Potions.AWKWARD, baseIngredient,   set.basePotion);
        builder.addMix(set.basePotion, Items.REDSTONE, set.longPotion);
        builder.addMix(set.basePotion, Items.GLOWSTONE_DUST, set.strongPotion);
    }
}
