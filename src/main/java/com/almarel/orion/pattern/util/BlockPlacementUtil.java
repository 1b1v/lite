package com.almarel.orion.pattern.util;

import com.fastasyncworldedit.core.registry.state.PropertyKey;
import com.sk89q.worldedit.WorldEditException;
import com.sk89q.worldedit.extent.Extent;
import com.sk89q.worldedit.regions.Region;
import com.sk89q.worldedit.world.block.BlockState;
import com.sk89q.worldedit.world.block.BlockType;

import javax.annotation.Nullable;

public final class BlockPlacementUtil {

    private BlockPlacementUtil() {
        // Утилитный класс не должен инстанцироваться
    }

    /**
     * Указывает, входит ли блок в selection, переданный парсером.
     * Отсутствие selection означает, что вызывающая среда не предоставила границу.
     */
    public static boolean isWithinRegion(@Nullable Region region, int x, int y, int z) {
        return region == null || region.contains(x, y, z);
    }

    /**
     * Проверяет, что обе половины двойного растения входят в разрешённую область.
     */
    public static boolean canPlaceDoublePlant(@Nullable Region region, int x, int y, int z) {
        return isWithinRegion(region, x, y, z)
                && isWithinRegion(region, x, y + 1, z);
    }

    /**
     * Устанавливает двойное растение (tall grass, tall flower, tall seagrass).
     * Вызывающий код ОБЯЗАН предварительно проверить, что блоки на (y) и (y + 1)
     * подходят для установки (воздух/вода). Если верхняя половина не входит в selection,
     * ни нижняя, ни верхняя половина не записываются.
     *
     * @return true, если блок поддерживает половинки, область включает обе половины,
     *         и обе половины были отправлены в extent.
     */
    public static boolean placeDoublePlant(Extent extent, @Nullable Region region,
                                           int x, int y, int z, BlockState baseState) throws WorldEditException {
        if (!canPlaceDoublePlant(region, x, y, z)) {
            return false;
        }

        BlockType type = baseState.getBlockType();
        if (!type.hasProperty(PropertyKey.HALF)) {
            return false;
        }

        Object lowerProp = type.getProperty(PropertyKey.HALF).getValueFor("lower");
        Object upperProp = type.getProperty(PropertyKey.HALF).getValueFor("upper");
        if (lowerProp == null || upperProp == null) {
            return false;
        }

        BlockState finalBottom = baseState.with(PropertyKey.HALF, lowerProp);
        BlockState finalTop = baseState.with(PropertyKey.HALF, upperProp);

        extent.setBlock(x, y, z, finalBottom);
        extent.setBlock(x, y + 1, z, finalTop);
        return true;
    }
}
