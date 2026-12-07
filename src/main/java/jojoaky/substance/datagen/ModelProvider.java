package jojoaky.substance.datagen;

import jojoaky.substance.Substance;
import jojoaky.substance.content.flask.FilledFlaskItem;
import jojoaky.substance.content.flask.ModFlasks;
import jojoaky.substance.register.ModFluids;
import jojoaky.substance.register.ModItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class ModelProvider extends BlockStateProvider {
    private static final ResourceLocation CHEMICAL_BUCKET_TEMPLATE = Substance.resource("item/_template_bucket");
    private static final ResourceLocation CHEMICAL_FLASK_TEMPLATE = Substance.resource("item/_template_flask");

    private static final ItemLike[] SIMPLE_MODEL_ITEMS = {
            ModItems.TRAY,
            ModItems.WHITE_OIL_TRAY,
            ModItems.BLUE_OIL_TRAY,
            ModItems.SCULK_CATALYST_CRYSTAL,
            ModItems.CYANIDE,
            ModItems.IODINE,
            ModItems.PSEUDO,
            ModItems.WHITE_PHOSPHORUS,
            ModItems.RED_PHOSPHORUS,
            ModItems.HERB_SEEDS,
            ModItems.HERB_BUD,
            ModItems.DRIED_HERB_BUD,
            ModItems.EPHEDRA_SEEDS,
            ModItems.EPHEDRA_BUNDLE,
            ModItems.CHILI_SEEDS,
            ModItems.CHILI_PEPPER,
            ModItems.TOBACCO_SEEDS,
            ModItems.RIPE_TOBACCO_LEAF,
            ModItems.DRIED_TOBACCO_LEAF,
            ModItems.GAS_BOTTLE,
            ModItems.GAS_BOTTLE_OXYGEN,
            ModItems.GAS_BOTTLE_HYDROGEN,
            ModItems.GAS_BOTTLE_NITROGEN,
            ModFlasks.EMPTY_FLASK,
            ModFlasks.LAVA_FLASK,
            ModItems.WHITE_CRYSTALS,
            ModItems.WHITE_CRYSTALS_CHILI,
            ModItems.BLUE_CRYSTALS,
    };

    public ModelProvider(PackOutput output, ExistingFileHelper existingFiles) {
        super(output, Substance.MOD_ID, existingFiles);
    }

    @Override
    protected void registerStatesAndModels() {
        ModelFile air = new ModelFile.UncheckedModelFile(ResourceLocation.withDefaultNamespace("block/air"));
        for (ModFluids.ChemicalFluidSet fluid : ModFluids.ALL_FLUIDS) {
            simpleBlock(fluid.block(), air);
            inherit(fluid.bucket(), CHEMICAL_BUCKET_TEMPLATE);
        }

        for (ItemLike item : SIMPLE_MODEL_ITEMS) {
            itemModels().basicItem(item.asItem());
        }

        for (ModFlasks.FlaskEntry entry : ModFlasks.ALL_FLASK_ENTRIES) {
            FilledFlaskItem flask = entry.flask();
            if (!flask.useCustomModel) {
                inherit(flask, CHEMICAL_FLASK_TEMPLATE);
            }
        }
    }

    private void inherit(Item item, ResourceLocation parent) {
        itemModels().withExistingParent(BuiltInRegistries.ITEM.getKey(item).getPath(), parent);
    }
}
