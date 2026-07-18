package org.betterx.bclib.client.models;

import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.block.dispatch.ModelState;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.Direction;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector4f;

@Environment(EnvType.CLIENT)
public class UnbakedQuad {
    private static final Vector4f POS = new Vector4f();
    private final float[] data = new float[20]; // 4 points with 3 positions and 2 uvs, 4 * (3 + 2)
    private Direction dir = Direction.UP;
    private boolean useShading = false;
    private int spriteIndex;

    public void addData(int index, float value) {
        data[index] = value;
    }

    public void setSpriteIndex(int index) {
        spriteIndex = index;
    }

    public void setDirection(Direction dir) {
        this.dir = dir;
    }

    public void setShading(boolean useShading) {
        this.useShading = useShading;
    }

    public Vector3f getPos(int index, Vector3f result) {
        int dataIndex = index * 5;
        float x = data[dataIndex++];
        float y = data[dataIndex++];
        float z = data[dataIndex];
        result.set(x, y, z);
        return result;
    }

    public BakedQuad bake(TextureAtlasSprite[] sprites, ModelState modelState) {
        Matrix4fc matrix = modelState.transformation().getMatrix();
        TextureAtlasSprite sprite = sprites[spriteIndex];
        Vector3f[] positions = new Vector3f[4];
        long[] packedUvs = new long[4];
        for (int i = 0; i < 4; i++) {
            int dataIndex = i * 5;
            float x = data[dataIndex++]; // X
            float y = data[dataIndex++]; // Y
            float z = data[dataIndex++]; // Z
            POS.set(x, y, z, 0);
            POS.mul(matrix);
            positions[i] = new Vector3f(POS.x(), POS.y(), POS.z());
            float u = sprite.getU(data[dataIndex++]);
            float v = sprite.getV(data[dataIndex]);
            packedUvs[i] = ((long) Float.floatToRawIntBits(u) << 32)
                    | (Float.floatToRawIntBits(v) & 0xFFFFFFFFL);
        }
        var material = new BakedQuad.MaterialInfo(
                sprite,
                ChunkSectionLayer.byTransparency(sprite.transparency()),
                RenderTypes.itemCutout(sprite.atlasLocation()),
                0,
                useShading,
                0
        );
        return new BakedQuad(
                positions[0], positions[1], positions[2], positions[3],
                packedUvs[0], packedUvs[1], packedUvs[2], packedUvs[3],
                dir,
                material
        );
    }
}
