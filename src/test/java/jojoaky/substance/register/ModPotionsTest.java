package jojoaky.substance.register;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModPotionsTest {
    private static PotionBrewing brewing;

    @BeforeAll
    static void buildBrewing() {
        PotionBrewing.Builder builder = new PotionBrewing.Builder(FeatureFlags.VANILLA_SET);
        PotionBrewing.addVanillaMixes(builder);
        ModPotions.addMixes(builder);
        brewing = builder.build();
    }

    @Test
    void everyEffectHasAPotionSet() {
        Set<Object> effects = new HashSet<>();
        ModPotions.ALL_POTIONS.forEach(set -> effects.add(set.effect().value()));

        assertEquals(7, ModPotions.ALL_POTIONS.size());
        assertEquals(7, effects.size(), "each effect should have exactly one potion set");
    }

    @Test
    void potionsUseTheConfiguredDurationsAndAmplifiers() {
        for (ModPotions.PotionSet set : ModPotions.ALL_POTIONS) {
            assertEffect(set.basePotion(), set, ModPotions.BASE_DURATION, 0);
            assertEffect(set.longPotion(), set, ModPotions.LONG_DURATION, 0);
            assertEffect(set.strongPotion(), set, ModPotions.STRONG_DURATION, ModPotions.STRONG_AMPLIFIER);
        }
    }

    @Test
    void brewingChainMatchesMaster() {
        for (ModPotions.PotionSet set : ModPotions.ALL_POTIONS) {
            ItemStack base = brew(potion(Potions.AWKWARD), new ItemStack(set.ingredient().get()));
            assertPotion(set.basePotion(), base);
            assertPotion(set.longPotion(), brew(base, new ItemStack(Items.REDSTONE)));
            assertPotion(set.strongPotion(), brew(base, new ItemStack(Items.GLOWSTONE_DUST)));
        }
    }

    private static ItemStack brew(ItemStack input, ItemStack ingredient) {
        assertTrue(brewing.hasMix(input, ingredient), () -> "no mix for " + input + " + " + ingredient);
        return brewing.mix(ingredient, input);
    }

    private static ItemStack potion(Holder<Potion> potion) {
        return PotionContents.createItemStack(Items.POTION, potion);
    }

    private static void assertPotion(Holder<Potion> expected, ItemStack actual) {
        PotionContents contents = actual.getOrDefault(net.minecraft.core.component.DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
        assertTrue(contents.is(expected), () -> "expected " + expected.getRegisteredName() + " but got " + contents);
    }

    private static void assertEffect(Holder<Potion> potion, ModPotions.PotionSet set, int duration, int amplifier) {
        List<MobEffectInstance> effects = potion.value().getEffects();
        assertEquals(1, effects.size());
        assertEquals(set.effect(), effects.getFirst().getEffect());
        assertEquals(duration, effects.getFirst().getDuration());
        assertEquals(amplifier, effects.getFirst().getAmplifier());
    }
}
