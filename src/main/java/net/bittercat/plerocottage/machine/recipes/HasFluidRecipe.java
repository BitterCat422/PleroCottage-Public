package net.bittercat.plerocottage.machine.recipes;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

public interface HasFluidRecipe {
    FluidStack getFluidStack();

    default boolean isFluidStackMatch(FluidStack fluidStack) {
        return fluidStack.containsFluid(this.getFluidStack());
    }

    default boolean isFluidStackMatch(FluidTank fluidTank) {
        return this.isFluidStackMatch(fluidTank.getFluid());
    }
}
