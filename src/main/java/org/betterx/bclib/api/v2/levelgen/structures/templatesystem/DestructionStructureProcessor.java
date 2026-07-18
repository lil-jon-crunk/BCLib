package org.betterx.bclib.api.v2.levelgen.structures.templatesystem;

import org.betterx.bclib.util.BlocksHelper;
import org.betterx.bclib.util.MHelper;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

public class DestructionStructureProcessor implements StructureProcessor {
    private static final MapCodec<DestructionStructureProcessor> CODEC = MapCodec.unit(DestructionStructureProcessor::new);
    private int chance = 4;

    public void setChance(int chance) {
        this.chance = chance;
    }

    @Override
    public StructureBlockInfo processBlock(
            LevelReader worldView,
            BlockPos pos,
            BlockPos blockPos,
            BlockPos relativePos,
            StructureBlockInfo structureBlockInfo,
            StructurePlaceSettings structurePlacementData
    ) {
        if (!BlocksHelper.isInvulnerable(
                structureBlockInfo.state(),
                worldView,
                structureBlockInfo.pos()
        ) && MHelper.RANDOM.nextInt(chance) == 0) {
            return null;
        }
        return structureBlockInfo;
    }

    @Override
    public MapCodec<DestructionStructureProcessor> codec() {
        return CODEC;
    }
}
