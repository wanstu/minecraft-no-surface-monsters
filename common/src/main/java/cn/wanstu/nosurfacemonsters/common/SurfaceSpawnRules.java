package cn.wanstu.nosurfacemonsters.common;

import java.util.function.IntPredicate;
import java.util.function.IntSupplier;

public final class SurfaceSpawnRules {
    public static final int MIN_UNDERGROUND_DEPTH = 8;

    private SurfaceSpawnRules() {
    }

    public static boolean isSurface(
        boolean obviousSurfaceFloor,
        boolean undergroundCompatibleFloor,
        boolean canSeeSky,
        IntSupplier undergroundDepth
    ) {
        if (obviousSurfaceFloor) {
            return true;
        }
        if (!undergroundCompatibleFloor) {
            return true;
        }
        if (canSeeSky) {
            return true;
        }
        return undergroundDepth.getAsInt() < MIN_UNDERGROUND_DEPTH;
    }

    /**
     * The vanilla NO_LEAVES heightmap still includes logs (and some modded tagged
     * leaves). Only correct that heightmap when its highest block is tagged as
     * a tree block. All other obstruction rules stay vanilla, including planks.
     *
     * Each predicate examines the block at the given world Y in the spawn column.
     * The second predicate must use the heightmap's own blocking predicate.
     * No column scan occurs unless the heightmap top is a tagged tree block.
     */
    public static int depthBelowNonTreeCover(
        int spawnY,
        int heightmapY,
        IntPredicate isTreeBlockAt,
        IntPredicate isHeightmapBlockingAt
    ) {
        if (heightmapY <= spawnY || !isTreeBlockAt.test(heightmapY - 1)) {
            return heightmapY - spawnY;
        }

        for (int y = heightmapY - 2; y >= spawnY; y--) {
            if (!isTreeBlockAt.test(y) && isHeightmapBlockingAt.test(y)) {
                return y + 1 - spawnY;
            }
        }
        return 0;
    }
}
