package dev.randomexplosions.mixin;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.monster.Creeper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Creeper.class)
public interface CreeperAccessor {
    @Accessor("DATA_IS_POWERED")
    static EntityDataAccessor<Boolean> powered() {
        throw new AssertionError();
    }

    /** The length of the fuse in ticks. */
    @Accessor
    void setMaxSwell(int ticks);
}
