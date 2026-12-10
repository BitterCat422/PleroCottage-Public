package net.bittercat.plerocottage.data;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import com.google.gson.JsonObject;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;

public final class RecipeUnlockProvider implements DataProvider {

    private final Path resourcesRoot;
    private final PackOutput.PathProvider advancementPaths;

    public RecipeUnlockProvider(PackOutput output) {
        String root = System.getProperty("plerocottage.resources");
        this.resourcesRoot = Path.of(root == null ? "src/main/resources" : root);
        this.advancementPaths = output.createPathProvider(PackOutput.Target.DATA_PACK, "advancement");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        RecipeUnlockAdvancements unlocks = new RecipeUnlockAdvancements(this.resourcesRoot);
        List<CompletableFuture<?>> writes = new ArrayList<>();
        unlocks.entries().forEach((id, json) ->
            writes.add(DataProvider.saveStable(output, json, this.advancementPaths.json(id))));
        return CompletableFuture.allOf(writes.toArray(CompletableFuture<?>[]::new));
    }

    @Override
    public String getName() {
        return "Plero Cottage recipe unlock advancements";
    }
}
