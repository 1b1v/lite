package com.almarel.orion.mask;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.sk89q.worldedit.WorldEdit;

@Singleton
public class FaweMaskHook {

    private final WorldEdit worldEdit;
    private final RoadMaskComputer roadMaskComputer;

    @Inject
    public FaweMaskHook(WorldEdit worldEdit, RoadMaskComputer roadMaskComputer) {
        this.worldEdit = worldEdit;
        this.roadMaskComputer = roadMaskComputer;
    }

    public void registerAll() {
        worldEdit.getMaskFactory().register(new AroundMaskParser(worldEdit));
        worldEdit.getMaskFactory().register(new RoadMaskParser(worldEdit, roadMaskComputer));
    }
}