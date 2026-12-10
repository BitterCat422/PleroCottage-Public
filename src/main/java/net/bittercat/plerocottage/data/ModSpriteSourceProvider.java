package net.bittercat.plerocottage.data;

import java.util.concurrent.CompletableFuture;

import net.bittercat.plerocottage.PleroCottage;
import net.minecraft.client.renderer.texture.atlas.sources.DirectoryLister;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.common.data.SpriteSourceProvider;

public final class ModSpriteSourceProvider extends SpriteSourceProvider {

    public ModSpriteSourceProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider,
                                   ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, PleroCottage.MODID, existingFileHelper);
    }

    @Override
    protected void gather() {
        atlas(SIGNS_ATLAS)
            .addSource(new DirectoryLister("entity/signs", "entity/signs/"))
            .addSource(new DirectoryLister("entity/signs/hanging", "entity/signs/hanging/"));
        atlas(BEDS_ATLAS).addSource(new DirectoryLister("entity/bed", "entity/bed/"));
        atlas(SHULKER_BOXES_ATLAS).addSource(new DirectoryLister("entity/shulker_box", "entity/shulker_box/"));
    }
}
