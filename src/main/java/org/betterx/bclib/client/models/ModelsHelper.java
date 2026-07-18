package org.betterx.bclib.client.models;

import com.mojang.math.Quadrant;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.dispatch.Variant;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.random.WeightedList;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import java.util.Optional;

@Environment(EnvType.CLIENT)
public class ModelsHelper {
    @Deprecated(forRemoval = true, since = "1.21.7")
    public static BlockModel fromPattern(Optional<String> pattern) {
        // Runtime JSON parsing was removed from BlockModel in 26.2. This deprecated compatibility
        // path is no longer wired into model loading and therefore has no runtime model to return.
        return null;
    }

    public static BlockModel createItemModel(Identifier resourceLocation) {
        return fromPattern(PatternsHelper.createItemGenerated(resourceLocation));
    }

    public static BlockModel createHandheldItem(Identifier resourceLocation) {
        return fromPattern(PatternsHelper.createItemHandheld(resourceLocation));
    }

    public static BlockModel createBlockItem(Identifier resourceLocation) {
        Optional<String> pattern = PatternsHelper.createJson(BasePatterns.ITEM_BLOCK, resourceLocation);
        return fromPattern(pattern);
    }

    public static BlockModel createBlockEmpty(Identifier resourceLocation) {
        Optional<String> pattern = PatternsHelper.createJson(BasePatterns.BLOCK_EMPTY, resourceLocation);
        return fromPattern(pattern);
    }

    public static MultiVariant createMultiVariant(
            Identifier resourceLocation,
            Quadrant rotX,
            Quadrant rotY,
            boolean uvLock
    ) {

        Variant variant = new Variant(resourceLocation, new Variant.SimpleModelState(rotX, rotY, Quadrant.R0, uvLock));
        return new MultiVariant(WeightedList.<Variant>builder().add(variant).build());
    }

    public static MultiVariant createBlockSimple(Identifier resourceLocation) {
        return createMultiVariant(resourceLocation, Quadrant.R0, Quadrant.R0, false);
    }

    public static MultiVariant createFacingModel(
            Identifier resourceLocation,
            Direction facing,
            boolean uvLock,
            boolean inverted
    ) {
        if (inverted) {
            facing = facing.getOpposite();
        }
        Quadrant qY;
        switch (facing) {
            case NORTH:
                qY = Quadrant.R180;
                break;
            case SOUTH:
                qY = Quadrant.R0;
                break;
            case WEST:
                qY = Quadrant.R90;
                break;
            case EAST:
                qY = Quadrant.R270;
                break;
            default:
                throw new IllegalArgumentException("Invalid facing direction: " + facing);
        }
        return createMultiVariant(resourceLocation, Quadrant.R0, qY, uvLock);
    }

    public static MultiVariant createRotatedModel(Identifier resourceLocation, Direction.Axis axis) {
        Quadrant qX, qY;
        switch (axis) {
            case X:
                qX = Quadrant.R90;
                qY = Quadrant.R90;
                break;
            case Z:
                qX = Quadrant.R90;
                qY = Quadrant.R0;
                break;
            default:
                qX = Quadrant.R0;
                qY = Quadrant.R0;
                break;
        }
        return createMultiVariant(resourceLocation, qX, qY, false);
    }

    public static MultiVariant createRandomTopModel(Identifier resourceLocation) {
        return new MultiVariant(
                WeightedList.<Variant>builder()
                            .add(
                                    new Variant(
                                            resourceLocation,
                                            new Variant.SimpleModelState(Quadrant.R0, Quadrant.R0, Quadrant.R0, false)
                                    ), 1
                            )
                            .add(
                                    new Variant(
                                            resourceLocation,
                                            new Variant.SimpleModelState(Quadrant.R0, Quadrant.R90, Quadrant.R0, false)
                                    ), 1
                            )
                            .add(
                                    new Variant(
                                            resourceLocation,
                                            new Variant.SimpleModelState(Quadrant.R0, Quadrant.R180, Quadrant.R0, false)
                                    ), 1
                            )
                            .add(
                                    new Variant(
                                            resourceLocation,
                                            new Variant.SimpleModelState(Quadrant.R0, Quadrant.R270, Quadrant.R0, false)
                                    ), 1
                            )
                            .build()
        );
    }
}
