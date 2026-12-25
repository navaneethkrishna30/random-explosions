package dev.randomexplosions;

import dev.randomexplosions.mixin.CreeperAccessor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.monster.Creeper;

/** What appears on a player. All of them are lit and explode after four seconds. */
enum Explosive {
    TNT("tnt", "TNT", "TNT"),
    CREEPER("creeper", "Creeper", "Creepers"),
    CHARGED_CREEPER("charged-creeper", "Charged Creeper", "Charged Creepers");

    private static final int FUSE = 80;

    final String id;
    final String name;
    final String plural;

    Explosive(String id, String name, String plural) {
        this.id = id;
        this.name = name;
        this.plural = plural;
    }

    void drop(ServerPlayer player) {
        ServerLevel level = player.level();
        double x = player.getX(), y = player.getY(), z = player.getZ();
        if (this == TNT) {
            PrimedTnt tnt = new PrimedTnt(level, x, y, z, null);
            tnt.setFuse(FUSE);
            level.addFreshEntity(tnt);
            level.playSound(null, x, y, z, SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 1, 1);
            return;
        }
        Creeper creeper = new Creeper(EntityTypes.CREEPER, level);
        creeper.snapTo(x, y, z, player.getYRot(), 0);
        // the normal fuse of 1.5 seconds is too short to outrun a charged creeper
        ((CreeperAccessor) creeper).setMaxSwell(FUSE);
        if (this == CHARGED_CREEPER) creeper.getEntityData().set(CreeperAccessor.powered(), true);
        creeper.ignite();
        level.addFreshEntity(creeper);
    }
}
