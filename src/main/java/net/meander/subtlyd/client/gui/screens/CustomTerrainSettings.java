package net.meander.subtlyd.client.gui.screens;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.meander.subtlyd.util.MthSD;
import net.meander.subtlyd.util.UtilSD;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

import java.nio.file.Files;
import java.nio.file.Path;

public class CustomTerrainSettings {
    public static final double MAX_BIOME_SCALE = 16.0; // To match Large Biomes
    public static final double MIN_BIOME_SCALE = 1.0 / MAX_BIOME_SCALE;
    public static final double DEFAULT_BIOME_SCALE = 1.5;
    public static final double UI_DEFAULT_BIOME_SCALE = 1.0; // Vanilla

    public static final double MIN_OCEAN_DEPTH = 1.0;
    public static final double MAX_OCEAN_DEPTH = 4.0;
    public static final double DEFAULT_OCEAN_DEPTH = MAX_OCEAN_DEPTH;
    public static final double UI_DEFAULT_OCEAN_DEPTH = MIN_OCEAN_DEPTH;
    public static final double[] OCEAN_DEPTH_STEPS = { 1.0, 2.0, 3.0, 4.0 };

    private static final String DATA_FILE = "custom_terrain_settings.json";
    private static final Gson PRETTY_GSON = new GsonBuilder().setPrettyPrinting().create();

    private static boolean isWorldCopy = false;
    public static double masterScale = DEFAULT_BIOME_SCALE;
    public static double continentScale = DEFAULT_BIOME_SCALE;
    public static double biomeScale = DEFAULT_BIOME_SCALE;
    public static double erosionScale = DEFAULT_BIOME_SCALE;
    public static double oceanDepthScale = DEFAULT_OCEAN_DEPTH;
    private static Path sourceWorldRoot = null;

    public record TerrainData(double masterScale, double continentScale, double biomeScale, double erosionScale, double oceanDepthScale) {
        public static final Codec<TerrainData> CODEC = RecordCodecBuilder.create(
                instance -> instance.group(
                        Codec.DOUBLE.optionalFieldOf("master_scale", DEFAULT_BIOME_SCALE).forGetter(TerrainData::masterScale),
                        Codec.DOUBLE.optionalFieldOf("continent_scale", DEFAULT_BIOME_SCALE).forGetter(TerrainData::continentScale),
                        Codec.DOUBLE.optionalFieldOf("biome_scale", DEFAULT_BIOME_SCALE).forGetter(TerrainData::biomeScale),
                        Codec.DOUBLE.optionalFieldOf("erosion_scale", DEFAULT_BIOME_SCALE).forGetter(TerrainData::erosionScale),
                        Codec.DOUBLE.optionalFieldOf("ocean_depth_scale", DEFAULT_OCEAN_DEPTH).forGetter(TerrainData::oceanDepthScale)
                ).apply(instance, TerrainData::new)
        );
    }

    private static double snapAndClampLoadedBiomeScale(double scale) {
        return scale == DEFAULT_BIOME_SCALE ? scale : snapAndClampBiomeScale(scale);
    }

    public static double snapAndClampBiomeScale(double scale) {
        return Math.clamp(MthSD.snapToPowerOf2(scale), MIN_BIOME_SCALE, MAX_BIOME_SCALE);
    }

    public static double snapAndClampOceanDepth(double depth) {
        return MthSD.snapToSteps(depth, OCEAN_DEPTH_STEPS, MIN_OCEAN_DEPTH, MAX_OCEAN_DEPTH);
    }

    public static void setBiomeScale(double newBiomeScale) {
        double snappedScale = snapAndClampBiomeScale(newBiomeScale);
        biomeScale = snappedScale;
        continentScale = snappedScale;
        erosionScale = snappedScale;
        masterScale = snappedScale;
    }

    public static void reset() {
        if (isWorldCopy) {
            if (sourceWorldRoot != null) {
                loadSettingsFromFile(sourceWorldRoot);
            }

            return;
        }

        masterScale = UI_DEFAULT_BIOME_SCALE;
        continentScale = UI_DEFAULT_BIOME_SCALE;
        biomeScale = UI_DEFAULT_BIOME_SCALE;
        erosionScale = UI_DEFAULT_BIOME_SCALE;
        oceanDepthScale = UI_DEFAULT_OCEAN_DEPTH;
    }

    public static void applyTerrainData(TerrainData data) {
        masterScale = snapAndClampLoadedBiomeScale(data.masterScale());
        continentScale = snapAndClampLoadedBiomeScale(data.continentScale());
        biomeScale = snapAndClampLoadedBiomeScale(data.biomeScale());
        erosionScale = snapAndClampLoadedBiomeScale(data.erosionScale());
        oceanDepthScale = snapAndClampOceanDepth(data.oceanDepthScale());
    }

    private static CustomTerrainSettingsScreen getSettingsScreen() {
        Screen currentScreen = Minecraft.getInstance().gui.screen();

        return currentScreen instanceof CustomTerrainSettingsScreen screen ? screen : null;
    }

    private static double getSoftScale(double initialScale, double newScale) {
        return initialScale + (newScale - 1.0) * 0.15;
    }

    public static void applyMasterScale(double newMasterScale) {
        if (getSettingsScreen() != null) {
            double snappedScale = snapAndClampBiomeScale(newMasterScale);
            masterScale = snappedScale;
            continentScale = snappedScale;
            biomeScale = snappedScale;
            erosionScale = snappedScale;
            oceanDepthScale = snapAndClampOceanDepth(getSoftScale(UI_DEFAULT_OCEAN_DEPTH, snappedScale));
        }
    }

    public static void saveSettingsToFile(Path worldRoot) {
        try {
            if (!Files.exists(worldRoot)) {
                Files.createDirectories(worldRoot);
            }

            TerrainData terrainData = new TerrainData(masterScale, continentScale, biomeScale, erosionScale, oceanDepthScale);
            JsonElement encodedData = TerrainData.CODEC.encodeStart(JsonOps.INSTANCE, terrainData).getOrThrow(e -> new RuntimeException("Failed to encode settings: " + e));

            Files.writeString(worldRoot.resolve(DATA_FILE), PRETTY_GSON.toJson(encodedData));
        } catch (Exception e) {
            UtilSD.LOGGER.error("Error saving custom terrain settings to file: {}", e.getMessage());
        }
    }

    public static void loadSettingsFromFile(Path oldWorldRoot) {
        try {
            Path file = oldWorldRoot.resolve(DATA_FILE);
            sourceWorldRoot = oldWorldRoot;

            if (Files.exists(file)) {
                JsonElement jsonElement = JsonParser.parseString(Files.readString(file));
                TerrainData data = TerrainData.CODEC.parse(JsonOps.INSTANCE, jsonElement).getOrThrow(e -> new RuntimeException("Failed to decode settings: " + e));
                isWorldCopy = true;

                applyTerrainData(data);
            }
        } catch (Exception e) {
            UtilSD.LOGGER.error("Error loading custom terrain settings from file: {}", e.getMessage());
        }
    }
}