package jojoaky.substance.register;

import jojoaky.substance.Substance;
import jojoaky.substance.content.crops.ChiliCropBlock;
import jojoaky.substance.content.crops.EphedraCropBlock;
import jojoaky.substance.content.crops.LargeHerbBlock;
import jojoaky.substance.content.crops.TobaccoBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
public class ModBlocks {
    public static final DeferredRegister.Blocks REGISTRY = DeferredRegister.createBlocks(Substance.MOD_ID);
    public static final DeferredBlock<LargeHerbBlock> LARGE_HERB = REGISTRY.register("large_herb", () -> new LargeHerbBlock(
                    BlockBehaviour.Properties.of()
                            .sound(SoundType.GRASS)
                            .noCollission()
                            .instabreak()
                            .offsetType(BlockBehaviour.OffsetType.XZ)
                            .ignitedByLava()
    ));

    public static final DeferredBlock<EphedraCropBlock> EPHEDRA_CROP = REGISTRY.register("ephedra", () -> new EphedraCropBlock(
                    BlockBehaviour.Properties.of()
                            .sound(SoundType.CROP)
                            .noCollission()
                            .instabreak()
    ));

    public static final DeferredBlock<ChiliCropBlock> CHILI_CROP = REGISTRY.register("chili", () -> new ChiliCropBlock(
                    BlockBehaviour.Properties.of()
                            .sound(SoundType.CROP)
                            .noCollission()
                            .instabreak()
    ));

    public static final DeferredBlock<TobaccoBlock> TOBACCO = REGISTRY.register("tobacco", () -> new TobaccoBlock(
                    BlockBehaviour.Properties.of()
                            .sound(SoundType.GRASS)
                            .noCollission()
                            .instabreak()
                            .offsetType(BlockBehaviour.OffsetType.XZ)
                            .ignitedByLava()
    ));
}
