package net.meander.subtlyd.client.gui.screens;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.meander.subtlyd.data.worldgen.WorldGeneratorSD;
import net.meander.subtlyd.util.MthSD;
import net.meander.subtlyd.util.UtilSD;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

import java.nio.file.Files;
import java.nio.file.Path;

public class CustomTerrainSettings {
    private static final double MIN_VALUE_OCEAN = 0.1;
    private static final double MAX_VALUE_OCEAN = 2.0; //  TODO Test
    private static final String dataFile = "custom_terrain_settings.json";
    public static final double DEFAULT_SCALE = 2.0;
    public static final double DEFAULT_OCEAN_DEPTH = 1.5;
    private  static boolean isWorldCopy = false;
    public static double masterScale = DEFAULT_SCALE;
    public static double continentScale = DEFAULT_SCALE;
    public static double biomeScale = DEFAULT_SCALE;
    public static double erosionScale = DEFAULT_SCALE;
    public static double oceanDepthScale = DEFAULT_OCEAN_DEPTH;

    public record TerrainData(double masterScale, double continentScale, double biomeScale, double erosionScale, double oceanDepthScale) {
        public static final Codec<TerrainData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.DOUBLE.optionalFieldOf("master_scale", CustomTerrainSettingsScreen.initialMaster).forGetter(TerrainData::masterScale),
                Codec.DOUBLE.optionalFieldOf("continent_scale", CustomTerrainSettingsScreen.initialContinent).forGetter(TerrainData::continentScale),
                Codec.DOUBLE.optionalFieldOf("biome_scale", CustomTerrainSettingsScreen.initialBiome).forGetter(TerrainData::biomeScale),
                Codec.DOUBLE.optionalFieldOf("erosion_scale", CustomTerrainSettingsScreen.initialErosion).forGetter(TerrainData::erosionScale),
                Codec.DOUBLE.optionalFieldOf("ocean_depth_scale", CustomTerrainSettingsScreen.initialOceanDepth).forGetter(TerrainData::oceanDepthScale)
        ).apply(instance, TerrainData::new));
    }

    public static void reset() {
        if (!isWorldCopy) {
            masterScale = DEFAULT_SCALE;
            continentScale = DEFAULT_SCALE;
            biomeScale = DEFAULT_SCALE;
            erosionScale = DEFAULT_SCALE;
            oceanDepthScale = DEFAULT_OCEAN_DEPTH;
        } else {
            isWorldCopy = false;

            applyTerrainData(
                    new TerrainData(
                            CustomTerrainSettingsScreen.initialMaster,
                            CustomTerrainSettingsScreen.initialContinent,
                            CustomTerrainSettingsScreen.initialBiome,
                            CustomTerrainSettingsScreen.initialErosion,
                            CustomTerrainSettingsScreen.initialOceanDepth
                    )
            );
        }
    }

    public static void applyTerrainData(TerrainData data) {
        masterScale = data.masterScale();
        continentScale = data.continentScale();
        biomeScale = data.biomeScale();
        erosionScale = data.erosionScale();
        oceanDepthScale = data.oceanDepthScale();
    }

    private static CustomTerrainSettingsScreen getSettingsScreen() {
        Screen currentScreen = Minecraft.getInstance().gui.screen();

        return currentScreen instanceof CustomTerrainSettingsScreen screen ? screen : null;
    }

    private static double getSoftScale(double initialScale, double newScale) {
        return initialScale + (newScale - 1) * WorldGeneratorSD.SOFT_SCALAR;
    }

    public static void applyMasterScale(double newMasterScale) {
        if (getSettingsScreen() != null) {
            double snapped = MthSD.snapToPowerOf2(newMasterScale, MthSD.POWER_OF_2_STEPS[0], MthSD.POWER_OF_2_STEPS[8]);
            masterScale = snapped;
            continentScale = snapped;
            biomeScale = snapped;
            erosionScale = snapped;
            oceanDepthScale = Math.clamp(getSoftScale(CustomTerrainSettingsScreen.initialOceanDepth, newMasterScale), MIN_VALUE_OCEAN, MAX_VALUE_OCEAN);
        }
    }

    public static void saveSettingsToFile(Path worldRoot) {
        try {
            if (!Files.exists(worldRoot)) {
                Files.createDirectories(worldRoot);
            }

            TerrainData terrainData = new TerrainData(masterScale, continentScale, biomeScale, erosionScale, oceanDepthScale);
            JsonElement encodedData = TerrainData.CODEC.encodeStart(JsonOps.INSTANCE, terrainData).getOrThrow(e -> new RuntimeException("Failed to encode settings: " + e));

            Files.writeString(worldRoot.resolve(dataFile), encodedData.toString());
        } catch (Exception e) {
            UtilSD.LOGGER.error("Error saving custom terrain settings to file: {}", e.getMessage());
        }
    }

    public static void loadSettingsFromFile(Path oldWorldRoot) {
        try {
            Path file = oldWorldRoot.resolve(dataFile);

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