package org.betterx.bclib.util;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderOwner;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import org.jetbrains.annotations.Nullable;

/**
 * A stand-alone keyed holder that may already have its value bound.
 *
 * <p>Minecraft 26.2 sealed {@link Holder}; extending its supported reference implementation keeps
 * this compatibility helper usable without implementing the sealed interface directly.</p>
 */
public class FullReferenceHolder<T> extends Holder.Reference<T> {
    private static final HolderOwner<Object> STANDALONE_OWNER = new HolderOwner<>() {
    };

    private FullReferenceHolder(ResourceKey<T> resourceKey, @Nullable T value) {
        super(Type.STAND_ALONE, owner(), resourceKey, value);
    }

    @SuppressWarnings("unchecked")
    private static <T> HolderOwner<T> owner() {
        return (HolderOwner<T>) STANDALONE_OWNER;
    }

    public static <T> FullReferenceHolder<T> create(
            ResourceKey<Registry<T>> owner,
            ResourceKey<T> resourceKey,
            @Nullable T object
    ) {
        return new FullReferenceHolder<>(resourceKey, object);
    }

    public static <T> FullReferenceHolder<T> create(
            ResourceKey<Registry<T>> owner,
            Identifier id,
            @Nullable T object
    ) {
        return new FullReferenceHolder<>(ResourceKey.create(owner, id), object);
    }
}
