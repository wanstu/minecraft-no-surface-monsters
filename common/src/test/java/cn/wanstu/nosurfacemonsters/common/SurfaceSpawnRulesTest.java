package cn.wanstu.nosurfacemonsters.common;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntPredicate;

/** Dependency-free regression tests: run directly with java -ea. */
public final class SurfaceSpawnRulesTest {
    private static final String LOG = "tag:minecraft:logs";
    private static final String LEAVES = "tag:minecraft:leaves";
    private static final String PLANKS = "planks";
    private static final String STONE = "stone";

    private static int depth(int spawnY, int mapY, Map<Integer, String> blocks) {
        IntPredicate taggedTree = y -> LOG.equals(blocks.get(y)) || LEAVES.equals(blocks.get(y));
        IntPredicate heightmapBlocking = y -> blocks.containsKey(y);
        return SurfaceSpawnRules.depthBelowNonTreeCover(
            spawnY, mapY, taggedTree, heightmapBlocking
        );
    }

    private static void expect(int expected, int actual, String caseName) {
        if (actual != expected) {
            throw new AssertionError(caseName + ": expected=" + expected + " actual=" + actual);
        }
    }

    public static void main(String[] args) {
        // Under a tree only: neither a trunk nor leaves makes ground underground.
        Map<Integer, String> tree = new HashMap<>();
        tree.put(99, LOG);
        tree.put(98, LEAVES);
        tree.put(96, LOG);
        tree.put(64, STONE);
        expect(0, depth(65, 100, tree), "tree canopy is transparent");

        // Tree above a plank ceiling: wood planks remain a valid cover.
        tree.put(71, PLANKS);
        expect(7, depth(65, 100, tree), "plank ceiling is blocking");
        expect(13, depth(59, 100, tree), "plank ceiling supports underground depth");

        // Leaf-tagged blocks from other mods must also be ignored.
        Map<Integer, String> modLeaf = Map.of(99, LEAVES, 64, STONE);
        expect(0, depth(65, 100, modLeaf), "modded leaves using tag");

        // Normal stone/building roof: keep vanilla heightmap depth untouched.
        Map<Integer, String> roof = Map.of(99, STONE);
        expect(35, depth(65, 100, roof), "ordinary solid roof");

        // If the heightmap is already below the spawn, do not query the column.
        AtomicInteger calls = new AtomicInteger();
        int result = SurfaceSpawnRules.depthBelowNonTreeCover(65, 65,
            y -> { calls.incrementAndGet(); return true; },
            y -> { calls.incrementAndGet(); return true; });
        expect(0, result, "no cover above spawn");
        expect(0, calls.get(), "no unnecessary scan");

        // Preserve natural underground / surface logic and short circuiting.
        if (!SurfaceSpawnRules.isSurface(false, true, false, () -> 7)
            || SurfaceSpawnRules.isSurface(false, true, false, () -> 8)
            || !SurfaceSpawnRules.isSurface(true, true, false, () -> 999)) {
            throw new AssertionError("surface threshold or early exit regression");
        }
        System.out.println("SurfaceSpawnRulesTest: PASS (7 assertions)");
    }
}
