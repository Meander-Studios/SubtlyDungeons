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
    public static final double DEFAULT_BIOME_SCALE = 2.0;
    public static final double DEFAULT_OCEAN_DEPTH = 1.5;
    private static final double MAX_VALUE_OCEAN = 2.0;
    private static final double MIN_VALUE_OCEAN = 0.1;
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
        public static final Codec<TerrainData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.DOUBLE.optionalFieldOf("master_scale", DEFAULT_BIOME_SCALE).forGetter(TerrainData::masterScale),
                Codec.DOUBLE.optionalFieldOf("continent_scale", DEFAULT_BIOME_SCALE).forGetter(TerrainData::continentScale),
                Codec.DOUBLE.optionalFieldOf("biome_scale", DEFAULT_BIOME_SCALE).forGetter(TerrainData::biomeScale),
                Codec.DOUBLE.optionalFieldOf("erosion_scale", DEFAULT_BIOME_SCALE).forGetter(TerrainData::erosionScale),
                Codec.DOUBLE.optionalFieldOf("ocean_depth_scale", DEFAULT_OCEAN_DEPTH).forGetter(TerrainData::oceanDepthScale)
        ).apply(instance, TerrainData::new));
    }

    public static double snapAndClampBiomeScale(double scale) {
        return Math.clamp(MthSD.snapToPowerOf2(scale), MIN_BIOME_SCALE, MAX_BIOME_SCALE);
    }

    public static void setBiomeScale(double newBiomeScale) {
        double normalized = snapAndClampBiomeScale(newBiomeScale);
        biomeScale = normalized;
        continentScale = normalized;
        erosionScale = normalized;
        masterScale = normalized;
    }

    public static void reset() {
        if (isWorldCopy) {
            if (sourceWorldRoot != null) {
                loadSettingsFromFile(sourceWorldRoot);
            }

            return;
        }

        masterScale = DEFAULT_BIOME_SCALE;
        continentScale = DEFAULT_BIOME_SCALE;
        biomeScale = DEFAULT_BIOME_SCALE;
        erosionScale = DEFAULT_BIOME_SCALE;
        oceanDepthScale = DEFAULT_OCEAN_DEPTH;
    }

    public static void applyTerrainData(TerrainData data) {
        masterScale = snapAndClampBiomeScale(data.masterScale());
        continentScale = snapAndClampBiomeScale(data.continentScale());
        biomeScale = snapAndClampBiomeScale(data.biomeScale());
        erosionScale = snapAndClampBiomeScale(data.erosionScale());
        oceanDepthScale = Math.clamp(data.oceanDepthScale(), MIN_VALUE_OCEAN, MAX_VALUE_OCEAN);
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
            oceanDepthScale = Math.clamp(getSoftScale(DEFAULT_OCEAN_DEPTH, snappedScale), MIN_VALUE_OCEAN, MAX_VALUE_OCEAN);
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