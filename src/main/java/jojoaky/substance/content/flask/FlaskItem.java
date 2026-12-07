package jojoaky.substance.content.flask;

import net.minecraft.world.item.Item;
import net.neoforged.neoforge.fluids.FluidType;

public class FlaskItem extends Item {

    public FlaskItem(Properties properties) {
        super(properties);
    }

    public static final int CAPACITY = 10 * FluidType.BUCKET_VOLUME / 1000;
}
