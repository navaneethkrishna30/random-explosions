package dev.randomexplosions;

import dev.challengecore.Challenge;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/** One explosive with one trigger. Each is a challenge of its own, so every player can have a different one. */
final class Curse {
    private static final int TICKS_PER_SECOND = 20;
    private static final int DEFAULT_SECONDS = 20, DEFAULT_ONE_IN = 60;

    final Explosive explosive;
    /** True: every so many seconds. False: a dice roll every second. */
    final boolean timer;
    final Challenge challenge;
    private int ticks;

    Curse(Explosive explosive, boolean timer) {
        this.explosive = explosive;
        this.timer = timer;
        String id = explosive.id + (timer ? "-timer" : "-random");
        challenge = Challenge.register(id,
                timer ? explosive.name + " Timer" : "Random " + explosive.plural,
                timer ? "A lit " + explosive.name + " appears on you again and again, on a fixed timer."
                        : "A lit " + explosive.name + " can appear on you at any second.")
                .setting(timer ? DEFAULT_SECONDS : DEFAULT_ONE_IN, 1, 3600, n -> timer ? "every " + n + " s" : "1 in " + n + " chance each second")
                .onStart(server -> restart());
    }

    void restart() {
        ticks = 0;
    }

    void tick(MinecraftServer server) {
        if (!challenge.isRunning(server)) return;
        int value = challenge.value(server);
        if (++ticks < (timer ? value * TICKS_PER_SECOND : TICKS_PER_SECOND)) return;
        ticks = 0;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (player.isSpectator() || !player.isAlive() || !challenge.affects(player)) continue;
            if (timer || player.level().getRandom().nextInt(value) == 0) explosive.drop(player);
        }
    }
}
