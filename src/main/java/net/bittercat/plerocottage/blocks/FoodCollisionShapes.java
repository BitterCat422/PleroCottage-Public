package net.bittercat.plerocottage.blocks;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.Direction;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class FoodCollisionShapes {
    private static final Map<String, VoxelShape> SHAPES = load();
    private static final Map<String, List<double[]>> BOXES = loadBoxes();

    private FoodCollisionShapes() {}

    public static VoxelShape get(String blockName) {
        return SHAPES.getOrDefault(blockName, Shapes.block());
    }

    // 形状查询每刻、每帧都会发生，旋转后的形状算一次就够
    private static final Map<String, VoxelShape> ROTATED = new ConcurrentHashMap<>();

    public static VoxelShape get(String blockName, Direction facing) {
        if (facing == Direction.NORTH || !BOXES.containsKey(blockName)) {
            return get(blockName);
        }
        return ROTATED.computeIfAbsent(blockName + "|" + facing.getName(), key -> rotated(blockName, facing));
    }

    private static VoxelShape rotated(String blockName, Direction facing) {
        VoxelShape shape = Shapes.empty();
        for (double[] box : BOXES.get(blockName)) {
            double minX = box[0], minZ = box[2], maxX = box[3], maxZ = box[5];
            switch (facing) {
                case EAST -> {
                    minX = 16 - box[5];
                    maxX = 16 - box[2];
                    minZ = box[0];
                    maxZ = box[3];
                }
                case SOUTH -> {
                    minX = 16 - box[3];
                    maxX = 16 - box[0];
                    minZ = 16 - box[5];
                    maxZ = 16 - box[2];
                }
                case WEST -> {
                    minX = box[2];
                    maxX = box[5];
                    minZ = 16 - box[3];
                    maxZ = 16 - box[0];
                }
                default -> {
                }
            }
            shape = Shapes.or(shape, boxShape(minX, box[1], minZ, maxX, box[4], maxZ));
        }
        return shape;
    }

    private static Map<String, VoxelShape> load() {
        Map<String, VoxelShape> result = new HashMap<>();
        try (InputStream stream = FoodCollisionShapes.class.getResourceAsStream(
                "/assets/plerocottage/food_collision_shapes.json")) {
            if (stream == null) {
                return result;
            }
            JsonObject root = JsonParser.parseReader(
                new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
            for (Map.Entry<String, JsonElement> entry : root.entrySet()) {
                VoxelShape shape = Shapes.empty();
                JsonArray boxes = entry.getValue().getAsJsonArray();
                for (JsonElement element : boxes) {
                    JsonObject box = element.getAsJsonObject();
                    if (box.has("subtract") && box.get("subtract").getAsBoolean()) {
                        continue;
                    }
                    shape = Shapes.or(shape, boxShape(
                        box.get("minX").getAsDouble(), box.get("minY").getAsDouble(),
                        box.get("minZ").getAsDouble(), box.get("maxX").getAsDouble(),
                        box.get("maxY").getAsDouble(), box.get("maxZ").getAsDouble()));
                }
                result.put(entry.getKey(), shape);
            }
        } catch (RuntimeException | IOException ignored) {
            // 资源缺失时由调用方使用完整方块作为保底形状。
        }
        return result;
    }

    private static VoxelShape boxShape(double minX, double minY, double minZ,
                                       double maxX, double maxY, double maxZ) {
        return Block.box(Math.min(minX, maxX), Math.min(minY, maxY), Math.min(minZ, maxZ),
            Math.max(minX, maxX), Math.max(minY, maxY), Math.max(minZ, maxZ));
    }

    private static Map<String, List<double[]>> loadBoxes() {
        Map<String, List<double[]>> result = new HashMap<>();
        try (InputStream stream = FoodCollisionShapes.class.getResourceAsStream(
                "/assets/plerocottage/food_collision_shapes.json")) {
            if (stream == null) return result;
            JsonObject root = JsonParser.parseReader(
                new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
            for (Map.Entry<String, JsonElement> entry : root.entrySet()) {
                List<double[]> boxes = new ArrayList<>();
                for (JsonElement element : entry.getValue().getAsJsonArray()) {
                    JsonObject box = element.getAsJsonObject();
                    if (box.has("subtract") && box.get("subtract").getAsBoolean()) continue;
                    boxes.add(new double[] {
                        box.get("minX").getAsDouble(), box.get("minY").getAsDouble(),
                        box.get("minZ").getAsDouble(), box.get("maxX").getAsDouble(),
                        box.get("maxY").getAsDouble(), box.get("maxZ").getAsDouble()
                    });
                }
                result.put(entry.getKey(), List.copyOf(boxes));
            }
        } catch (RuntimeException | IOException ignored) {
        }
        return result;
    }
}
