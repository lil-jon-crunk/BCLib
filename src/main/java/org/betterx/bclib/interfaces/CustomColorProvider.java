package org.betterx.bclib.interfaces;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.Nullable;

public interface CustomColorProvider {
    int getColor(BlockState state, @Nullable BlockGetter world, @Nullable BlockPos pos);

}
