package dev.zenithknight.mcmods.entitytoggles;

import net.minecraft.world.phys.Vec3;

import java.util.Optional;

public interface PathfindInterface {
    Optional<Vec3> getPathfind();
    double getNavSpeed();
}
