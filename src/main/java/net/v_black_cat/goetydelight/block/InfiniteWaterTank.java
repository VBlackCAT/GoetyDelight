package net.v_black_cat.goetydelight.block;

import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * 无限量的水。
 *
 * <p>水量与容量都视为 {@link Integer#MAX_VALUE}，从中取水永不扣减存量——即无限量、
 * 且不限制输出（要多少给多少）。实现思路与 goety 本体的缠魂水槽（{@code haunted_jug}）一致。
 */
public class InfiniteWaterTank implements IFluidHandler {

    /** 用 Integer.MAX_VALUE 表示“无限” */
    public static final int INFINITE = Integer.MAX_VALUE;

    @Override
    public int getTanks() {
        return 1;
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
        return new FluidStack(Fluids.WATER, INFINITE);
    }

    @Override
    public int getTankCapacity(int tank) {
        return INFINITE;
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        return stack.isEmpty() || stack.is(Fluids.WATER);
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        // 本就满水：来者不拒，但不改变任何状态
        return resource == null ? 0 : resource.getAmount();
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        if (resource == null || resource.isEmpty() || !resource.is(Fluids.WATER)) {
            return FluidStack.EMPTY;
        }
        return drain(resource.getAmount(), action);
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        // 关键：不扣减存量，要多少给多少
        return maxDrain <= 0 ? FluidStack.EMPTY : new FluidStack(Fluids.WATER, maxDrain);
    }
}
