package com.sideflowgames.fulguritefusion;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

// Advancements that game events grant from code (the rest use vanilla triggers in
// data/fulguritefusion/advancement). Each one has a single "minecraft:impossible" criterion called "done".
public final class ModAdvancements {
    private ModAdvancements() {}

    public static final String PARTICLE_ACCELERATED = "particle_accelerated";
    public static final String FIRST_FUSION = "first_fusion";
    public static final String CATASTROPHE = "catastrophe";
    public static final String ALL_PAIRINGS = "all_pairings";

    public static void award(ServerPlayer player, String name) {
        if (player.level().getServer() == null) return;
        AdvancementHolder holder = player.level().getServer().getAdvancements()
                .get(Identifier.fromNamespaceAndPath(FulguriteFusion.MODID, name));
        if (holder != null) player.getAdvancements().award(holder, "done");
    }

    // Everyone within range of a block (the ones who saw it happen).
    public static void awardNear(ServerLevel level, BlockPos pos, double range, String name) {
        for (ServerPlayer player : level.players()) {
            if (player.blockPosition().closerThan(pos, range)) award(player, name);
        }
    }
}
