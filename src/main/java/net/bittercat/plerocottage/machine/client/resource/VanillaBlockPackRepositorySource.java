package net.bittercat.plerocottage.machine.client.resource;

import net.bittercat.plerocottage.machine.PleroCottageMachine;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.repository.RepositorySource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.fml.ModList;
import net.neoforged.neoforgespi.locating.IModFile;

import java.util.Optional;
import java.util.function.Consumer;

@OnlyIn(Dist.CLIENT)
public class VanillaBlockPackRepositorySource implements RepositorySource {
    private static final String DIR_NAME = "plerocottage-vanilla_blocks_add_item_textures";
    private static final String PACK_NAME = "vanilla_blocks_add_item_textures";
    private final Pack pack;

    public VanillaBlockPackRepositorySource() {
        PackLocationInfo location = new PackLocationInfo(
            PACK_NAME,
            Component.translatable("pack.plerocottage.vanilla_blocks_add_item_textures"),
            PackSource.BUILT_IN,
            Optional.empty()
        );
        Pack.ResourcesSupplier supplier = new Pack.ResourcesSupplier() {
            @Override
            public PackResources openPrimary(PackLocationInfo info) {
                IModFile file = ModList.get().getModFileById(PleroCottageMachine.MOD_ID).getFile();
                return new PathPackResources(info, file.findResource(DIR_NAME));
            }

            @Override
            public PackResources openFull(PackLocationInfo info, Pack.Metadata metadata) {
                return this.openPrimary(info);
            }
        };
        this.pack = Pack.readMetaAndCreate(
            location,
            supplier,
            PackType.CLIENT_RESOURCES,
            new PackSelectionConfig(false, Pack.Position.TOP, false)
        );
    }

    @Override
    public void loadPacks(Consumer<Pack> onLoad) {
        if (this.pack != null) {
            onLoad.accept(this.pack);
        }
    }
}
