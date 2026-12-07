package jojoaky.substance.content.flask;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

/** A flask represents one whole portion of fluid by its item identity. */
final class FlaskFluidHandler implements IFluidHandlerItem {
    private ItemStack container;

    FlaskFluidHandler(ItemStack container) {
        this.container = container;
    }

    @Override
    public ItemStack getContainer() {
        return container;
    }

    @Override
    public int getTanks() {
        return 1;
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
        return tank == 0 && container.getItem() instanceof FilledFlaskItem flask
                ? new FluidStack(flask.fluid, FlaskItem.CAPACITY) : FluidStack.EMPTY;
    }

    @Override
    public int getTankCapacity(int tank) {
        return tank == 0 ? FlaskItem.CAPACITY : 0;
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack resource) {
        if (tank != 0 || resource.isEmpty()) return false;
        if (container.getItem() instanceof FilledFlaskItem flask) {
            return resource.getFluid() == flask.fluid;
        }
        return FilledFlaskItem.getFlaskForFluid(resource.getFluid()) != null;
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        // Create simulates one item before splitting it from the belt stack.
        if ((action.execute() && container.getCount() != 1) || !container.is(ModFlasks.EMPTY_FLASK.get())
                || resource.getAmount() < FlaskItem.CAPACITY) return 0;
        var flask = FilledFlaskItem.getFlaskForFluid(resource.getFluid());
        if (flask == null) return 0;
        if (action.execute()) container = new ItemStack(flask);
        return FlaskItem.CAPACITY;
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        if (resource.isEmpty() || !FluidStack.isSameFluidSameComponents(resource, getFluidInTank(0))) {
            return FluidStack.EMPTY;
        }
        return drain(resource.getAmount(), action);
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        if ((action.execute() && container.getCount() != 1) || maxDrain < FlaskItem.CAPACITY) return FluidStack.EMPTY;
        FluidStack result = getFluidInTank(0);
        if (!result.isEmpty() && action.execute()) container = ModFlasks.EMPTY_FLASK.toStack();
        return result;
    }
}
