package net.meander.subtlyd.data.worldgen;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.biome.v1.ModificationPhase;
import net.meander.subtlyd.SharedConstantsSD;
import net.meander.subtlyd.client.gui.screens.CustomTerrainSettings;
import net.meander.subtlyd.data.worldgen.features.FeatureUtilsSD;
import net.meander.subtlyd.data.worldgen.placement.AquaticPlacementsSD;
import net.meander.subtlyd.data.worldgen.placement.MiscOverworldPlacementsSD;
import net.meander.subtlyd.data.worldgen.placement.VegetationPlacementsSD;
import net.meander.subtlyd.resources.IdentifierSD;
import net.meander.subtlyd.tags.BiomeTagsSD;
import net.meander.subtlyd.world.entity.EntityTypesSD;
import net.meander.subtlyd.world.entity.SpawnPlacementsSD;
import net.minecraft.SharedConstants;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.data.worldgen.TerrainProvider;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.pack.PackFormat;
import net.minecraft.server.packs.metadata.pack.PackMetadataSection;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.ARGB;
import net.minecraft.util.InclusiveRange;
import net.minecraft.util.Mth;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.NoiseRouterData;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunctions;
import net.minecraft.world.level.levelgen.densityfunction.generator.NoiseFunction;
import net.minecraft.world.level.levelgen.feature.FallenTreeFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.treedecorators.ShelfMushroomDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.trunkplacers.StraightTrunkPlacer;
import org.joml.Vector3f;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class WorldGeneratorSD implements DataProvider {
    private static final int TARGET_DEEP_OCEAN_FLOOR_Y = 0;
    private static final float DEEP_OCEAN_OFFSET = -0.2222F;
    private static final double METERS_PER_OFFSET_UNIT = (double) (NoiseRouterData.DENSITY_Y_ANCHOR_TOP - NoiseRouterData.DENSITY_Y_ANCHOR_BOTTOM)
            / (NoiseRouterData.DENSITY_Y_BOTTOM - NoiseRouterData.DENSITY_Y_TOP);
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final ResourceKey<DensityFunction> offsetKey = NoiseRouterData.OVERWORLD_FUNCTIONS.offset();
    private final PackOutput packOutput;
    private final CompletableFuture<HolderLookup.Provider> completableFuture;

    public WorldGeneratorSD(PackOutput output, CompletableFuture<HolderLookup.Provider> future) {
        packOutput = output;
        completableFuture = future;
    }

    private static Path resolveResourcePath(Path datapackRoot, ResourceKey<? extends Registry<?>> registryKey, Identifier identifier) {
        return datapackRoot.resolve("data").resolve(identifier.getNamespace()).resolve(registryKey.identifier().getPath()).resolve(identifier.getPath() + ".json");
    }

    private static void modifyTrees(final HolderLookup.Provider provider, final Path root, RegistryOps<JsonElement> ops) throws Exception {
        modifyTrees(provider, root, ops, null, null);
    }

    /**
     * @see TreeFeatures
     */
    private static void modifyTrees(final HolderLookup.Provider provider, final Path root, final RegistryOps<JsonElement> ops, final CachedOutput cache, List<CompletableFuture<?>> futures) throws Exception {
        final int birchBaseHeight = 7;
        final int birchRandHeightA = 2;
        final int birchRandHeightB = 1;
        final int oakBaseHeight = 6;
        final int oakRandHeightA = 2;
        final int oakRandHeightB = 2;
        final int superBirchRandHeightB = 6;

        List<ResourceKey<Feature>> birchTrees = getBirchTrees();
        List<ResourceKey<Feature>> oakTrees = getOakTrees();
        List<ResourceKey<Feature>> superBirchTrees = getSuperBirchTrees();
        List<List<ResourceKey<Feature>>> treeTypes = List.of(birchTrees, oakTrees, superBirchTrees);
        List<ResourceKey<Feature>> fallenTreeTypes = List.of(TreeFeatures.FALLEN_BIRCH_TREE, TreeFeatures.FALLEN_OAK_TREE, TreeFeatures.FALLEN_SUPER_BIRCH_TREE);

        for (List<ResourceKey<Feature>> treeType : treeTypes) {
            int baseHeight;
            int randHeightA;
            int randHeightB;

            if (treeType.equals(birchTrees)) {
                baseHeight = birchBaseHeight;
                randHeightA = birchRandHeightA;
                randHeightB = birchRandHeightB;
            } else if (treeType.equals(oakTrees)) {
                baseHeight = oakBaseHeight;
                randHeightA = oakRandHeightA;
                randHeightB = oakRandHeightB;
            } else if (treeType.equals(superBirchTrees)) {
                baseHeight = birchBaseHeight;
                randHeightA = birchRandHeightA;
                randHeightB = superBirchRandHeightB;
            } else {
                continue;
            }

            for (ResourceKey<Feature> feature : treeType) {
                JsonObject storedModification = getModifiedStraightTrunkTreeFeature(provider, ops, feature, baseHeight, randHeightA, randHeightB);
                Path outputPath = resolveResourcePath(root, Registries.FEATURE, feature.identifier());

                if (cache != null && futures != null) {
                    futures.add(DataProvider.saveStable(cache, storedModification, outputPath));
                } else {
                    Files.createDirectories(outputPath.getParent());
                    Files.writeString(outputPath, GSON.toJson(storedModification));
                }
            }
        }

        for (ResourceKey<Feature> fallenTreeType : fallenTreeTypes) {
            int minLength;
            int maxLength;

            if (fallenTreeType.equals(TreeFeatures.FALLEN_BIRCH_TREE)) {
                minLength = birchBaseHeight;
                maxLength = birchBaseHeight + birchRandHeightA + birchRandHeightB;
            } else if (fallenTreeType.equals(TreeFeatures.FALLEN_OAK_TREE)) {
                minLength = oakBaseHeight;
                maxLength = oakBaseHeight + oakRandHeightA + oakRandHeightB;
            } else if (fallenTreeType.equals(TreeFeatures.FALLEN_SUPER_BIRCH_TREE)) {
                minLength = birchBaseHeight;
                maxLength = birchBaseHeight + birchRandHeightA + superBirchRandHeightB;
            } else {
                continue;
            }

            JsonObject storedModification = getModifiedFallenTreeFeature(provider, ops, fallenTreeType, maxLength, minLength);
            Path outputPath = resolveResourcePath(root, Registries.FEATURE, fallenTreeType.identifier());

            if (cache != null && futures != null) {
                futures.add(DataProvider.saveStable(cache, storedModification, outputPath));
            } else {
                Files.createDirectories(outputPath.getParent());
                Files.writeString(outputPath, GSON.toJson(storedModification));
            }
        }
    }

    private static List<ResourceKey<Feature>> getBirchTrees() {
        final ResourceKey<Feature> birch = TreeFeatures.BIRCH;
        final ResourceKey<Feature> birchBees002 = TreeFeatures.BIRCH_BEES_002;
        final ResourceKey<Feature> birchBees0002 = TreeFeatures.BIRCH_BEES_0002;
        final ResourceKey<Feature> birchBees0002LeafLitter = TreeFeatures.BIRCH_BEES_0002_LEAF_LITTER;
        final ResourceKey<Feature> birchBees005 = TreeFeatures.BIRCH_BEES_005;

        return List.of(birch, birchBees002, birchBees0002, birchBees0002LeafLitter, birchBees005);
    }

    private static List<ResourceKey<Feature>> getSuperBirchTrees() {
        final ResourceKey<Feature> superBirchBees = TreeFeatures.SUPER_BIRCH_BEES;
        final ResourceKey<Feature> superBirchBees0002 = TreeFeatures.SUPER_BIRCH_BEES_0002;

        return List.of(superBirchBees, superBirchBees0002);
    }

    private static List<ResourceKey<Feature>> getOakTrees() {
        final ResourceKey<Feature> oak = TreeFeatures.OAK;
        final ResourceKey<Feature> oakBees002 = TreeFeatures.OAK_BEES_002;
        final ResourceKey<Feature> oakBeesLeafLitter = TreeFeatures.OAK_LEAF_LITTER;
        final ResourceKey<Feature> oakBees0002LeafLitter = TreeFeatures.OAK_BEES_0002_LEAF_LITTER;
        final ResourceKey<Feature> oakBees005 = TreeFeatures.OAK_BEES_005;

        return List.of(oak, oakBees002, oakBeesLeafLitter, oakBees0002LeafLitter, oakBees005);
    }

    private static JsonObject buildPackMeta() {
        final int packFormat = SharedConstants.getCurrentVersion().packVersion(PackType.SERVER_DATA).major();
        PackMetadataSection metadata = new PackMetadataSection(Component.translatable("createWorld.custom.pack"), new InclusiveRange<>(PackFormat.of(packFormat)));

        JsonElement encodedMetadata = PackMetadataSection.SERVER_TYPE.codec().encodeStart(JsonOps.INSTANCE, metadata).getOrThrow(IllegalStateException::new);
        JsonObject root = new JsonObject();

        root.add("pack", encodedMetadata);
        return root;
    }

    /**
     * @apiNote xzScale is deprecated, though is required for such precise control over biome scale.
     */
    @SuppressWarnings("deprecation")
    private static DensityFunction scaleDensityNode(final DensityFunction densityNode, final double scale) {
        if (scale > 0.0 && scale != 1.0) {
            if (densityNode instanceof NoiseFunction noiseFunction) {
                return new NoiseFunction(
                        noiseFunction.noise(),
                        noiseFunction.xzScale() / scale,
                        noiseFunction.yScale(),
                        noiseFunction.shiftX(),
                        noiseFunction.shiftY(),
                        noiseFunction.shiftZ()
                );
            }

            return densityNode.rewriteChildren(child -> scaleDensityNode(child, scale));
        }

        return densityNode;
    }

    private static Map<ResourceKey<DensityFunction>, Double> getScaledOverworldFunctions(
            final double biomeScale,
            final double continentScale,
            final double erosionScale
    ) {
        Map<ResourceKey<DensityFunction>, Double> scaledFunctions = new LinkedHashMap<>();

        scaledFunctions.put(NoiseRouterData.OVERWORLD_FUNCTIONS.temperature(), biomeScale);
        scaledFunctions.put(NoiseRouterData.OVERWORLD_FUNCTIONS.vegetation(), biomeScale);
        scaledFunctions.put(NoiseRouterData.OVERWORLD_FUNCTIONS.continents(), continentScale);
        scaledFunctions.put(NoiseRouterData.OVERWORLD_FUNCTIONS.erosion(), erosionScale);
        scaledFunctions.put(NoiseRouterData.RIDGES, continentScale);
        return scaledFunctions;
    }

    private static JsonObject getModifiedSimpleDensityFunction(final HolderLookup.Provider provider, final RegistryOps<JsonElement> regOps, final ResourceKey<DensityFunction> key, final double scale) {
        HolderLookup.RegistryLookup<DensityFunction> registry = provider.lookupOrThrow(Registries.DENSITY_FUNCTION);

        DensityFunction densityNode = registry.getOrThrow(key).value();
        DensityFunction scaledDensityNode = scaleDensityNode(densityNode, scale);

        JsonElement densityNodeElement = DensityFunction.CODEC.encodeStart(regOps, scaledDensityNode).getOrThrow(IllegalStateException::new);

        return densityNodeElement.getAsJsonObject();
    }

    /**
     * Creates a hermite smoothstep curve
     */
    private static DensityFunction smoothstep(final DensityFunction densityFunction) {
        DensityFunction clamped = densityFunction.clamp(0.0F, 1.0F);
        DensityFunction two = DensityFunctions.constant(2.0F);
        DensityFunction three = DensityFunctions.constant(3.0F);
        DensityFunction term = DensityFunctions.sub(three, DensityFunctions.mul(two, clamped));

        return DensityFunctions.mul(DensityFunctions.mul(clamped, clamped), term);
    }

    private static double offsetToSurfaceY(final double offset) {
        return NoiseRouterData.DENSITY_Y_ANCHOR_BOTTOM + (NoiseRouterData.DENSITY_Y_BOTTOM + offset) * METERS_PER_OFFSET_UNIT;
    }

    private static double surfaceYToOffset(final double surfaceY) {
        return (surfaceY - NoiseRouterData.DENSITY_Y_ANCHOR_BOTTOM) / METERS_PER_OFFSET_UNIT - NoiseRouterData.DENSITY_Y_BOTTOM;
    }

    private static double getMaxOceanDepthMultiplier(final int seaLevelY) {
        double deepOceanFloorY = offsetToSurfaceY(NoiseRouterData.GLOBAL_OFFSET + DEEP_OCEAN_OFFSET);

        return (seaLevelY - TARGET_DEEP_OCEAN_FLOOR_Y) / (seaLevelY - deepOceanFloorY);
    }

    private static JsonObject getModifiedOffsetDensityFunction(
            final HolderLookup.Provider provider,
            final RegistryOps<JsonElement> regOps,
            final int seaLevelY,
            final double continentScale,
            final double oceanDepthScale
    ) {
        HolderLookup.RegistryLookup<DensityFunction> registry = provider.lookupOrThrow(Registries.DENSITY_FUNCTION);

        double snappedDepth = CustomTerrainSettings.snapAndClampOceanDepth(oceanDepthScale);
        double depthRange = CustomTerrainSettings.MAX_OCEAN_DEPTH - CustomTerrainSettings.MIN_OCEAN_DEPTH;
        double depthProgress = (snappedDepth - CustomTerrainSettings.MIN_OCEAN_DEPTH) / depthRange;

        DensityFunction originalOffset = registry.getOrThrow(offsetKey).value();
        DensityFunction modifiedOffset = originalOffset;

        if (depthProgress > 0.0) {
            double depthMultiplier = Mth.lerp(depthProgress, 1.0, getMaxOceanDepthMultiplier(seaLevelY));
            DensityFunction continents = scaleDensityNode(
                    registry.getOrThrow(NoiseRouterData.OVERWORLD_FUNCTIONS.continents()).value(),
                    continentScale
            );
            DensityFunction oceanMask = smoothstep(DensityFunctions.clampedMap(
                    continents, TerrainProvider.OCEAN_CONTINENTALNESS, TerrainProvider.BEACH_CONTINENTALNESS, 1.0F, 0.0F
            ));

            DensityFunction submergence = DensityFunctions.max(
                    DensityFunctions.zero(),
                    DensityFunctions.sub(DensityFunctions.constant((float) surfaceYToOffset(seaLevelY)), originalOffset)
            );
            DensityFunction extraDepth = DensityFunctions.mul(
                    DensityFunctions.mul(submergence, oceanMask),
                    DensityFunctions.constant((float) (depthMultiplier - 1.0))
            );

            modifiedOffset = DensityFunctions.sub(originalOffset, extraDepth);
        }

        JsonElement offsetElement = DensityFunction.CODEC.encodeStart(regOps, modifiedOffset).getOrThrow(IllegalStateException::new);

        return offsetElement.getAsJsonObject();
    }

    private static List<TreeDecorator> getModifiedTrunkDecorator(final ResourceKey<Feature> key, final List<TreeDecorator> decorators) {
        List<TreeDecorator> modifiedDecorators = new ArrayList<>(decorators);

        if (getSuperBirchTrees().contains(key)) {
            modifiedDecorators.add(new ShelfMushroomDecorator(0.8F));
        }

        return modifiedDecorators;
    }

    private static TreeFeature.Builder getTreeFeatureBuilder(TreeFeature original, StraightTrunkPlacer modifiedTrunkPlacer) {
        TreeFeature.Builder builder = new TreeFeature.Builder(
                original.trunkProvider(),
                modifiedTrunkPlacer,
                original.foliageProvider(),
                original.foliagePlacer(),
                original.rootPlacer(),
                original.minimumSize(),
                original.belowTrunkProvider()
        );

        if (original.ignoreVines()) {
            builder.ignoreVines();
        }

        return builder;
    }

    private static JsonObject getModifiedStraightTrunkTreeFeature(final HolderLookup.Provider provider, final RegistryOps<JsonElement> regOps, final ResourceKey<Feature> featureKey, final int baseHeight, final int randHeightA, final int randHeightB) {
        HolderLookup.RegistryLookup<Feature> featureRegistry = provider.lookupOrThrow(Registries.FEATURE);
        Feature parsedFeature = featureRegistry.getOrThrow(featureKey).value();

        if (parsedFeature instanceof TreeFeature original) {
            StraightTrunkPlacer modifiedTrunkPlacer = new StraightTrunkPlacer(baseHeight, randHeightA, randHeightB);
            List<TreeDecorator> modifiedDecorators = getModifiedTrunkDecorator(featureKey, original.decorators());
            TreeFeature.Builder builder = getTreeFeatureBuilder(original, modifiedTrunkPlacer);

            builder.decorators(modifiedDecorators);

            Feature modified = builder.build();
            JsonElement newFeature = Feature.DIRECT_CODEC.encodeStart(regOps, modified).getOrThrow(IllegalStateException::new);

            return newFeature.getAsJsonObject();
        } else {
            throw new IllegalStateException("Feature: " + featureKey.identifier() + " is not of type TreeFeature");
        }
    }

    private static JsonObject getModifiedFallenTreeFeature(HolderLookup.Provider provider, RegistryOps<JsonElement> ops, ResourceKey<Feature> featureKey, final int maxInclusive, final int minInclusive) {
        HolderLookup.RegistryLookup<Feature> featureRegistry = provider.lookupOrThrow(Registries.FEATURE);
        Feature parsedFeature = featureRegistry.getOrThrow(featureKey).value();

        if (parsedFeature instanceof FallenTreeFeature original) {
            FallenTreeFeature modified = new FallenTreeFeature(
                    original.trunkProvider(),
                    UniformInt.of(minInclusive, maxInclusive),
                    original.stumpDecorators(),
                    original.logDecorators()
            );

            JsonElement newFallenTreeFeatureElement = Feature.DIRECT_CODEC.encodeStart(ops, modified).getOrThrow(IllegalStateException::new);

            return newFallenTreeFeatureElement.getAsJsonObject();
        } else {
            throw new IllegalStateException("Feature: " + featureKey.identifier() + " is not of type FallenTreeFeature.");
        }
    }

    public static void customizeWorldGeneration(Path tempPackDir) {
        try {
            HolderLookup.Provider provider = VanillaRegistries.createWorldLookup();
            RegistryOps<JsonElement> ops = provider.createSerializationContext(JsonOps.INSTANCE);

            HolderLookup.RegistryLookup<NoiseGeneratorSettings> noiseSettingsReg = provider.lookupOrThrow(Registries.NOISE_SETTINGS);
            NoiseGeneratorSettings overworldNoiseSettings = noiseSettingsReg.getOrThrow(NoiseGeneratorSettings.OVERWORLD).value();

            final Path packRoot = tempPackDir.resolve("custom_terrain");
            final Path offsetPath = resolveResourcePath(packRoot, Registries.DENSITY_FUNCTION, offsetKey.identifier());

            JsonObject packMeta = buildPackMeta();

            Files.createDirectories(packRoot);
            Files.createDirectories(offsetPath.getParent());
            Files.writeString(packRoot.resolve(PackResources.PACK_META), GSON.toJson(packMeta));

            Map<ResourceKey<DensityFunction>, Double> scaledFunctions = getScaledOverworldFunctions(
                    CustomTerrainSettings.biomeScale,
                    CustomTerrainSettings.continentScale,
                    CustomTerrainSettings.erosionScale
            );

            for (Map.Entry<ResourceKey<DensityFunction>, Double> entry : scaledFunctions.entrySet()) {
                Path functionPath = resolveResourcePath(packRoot, Registries.DENSITY_FUNCTION, entry.getKey().identifier());

                Files.createDirectories(functionPath.getParent());
                Files.writeString(functionPath, GSON.toJson(getModifiedSimpleDensityFunction(provider, ops, entry.getKey(), entry.getValue())));
            }

            Files.writeString(offsetPath, GSON.toJson(getModifiedOffsetDensityFunction(
                    provider,
                    ops,
                    overworldNoiseSettings.seaLevel(),
                    CustomTerrainSettings.continentScale,
                    CustomTerrainSettings.oceanDepthScale
            )));
            modifyTrees(provider, packRoot, ops);
        } catch (Exception e) {
            SharedConstantsSD.LOGGER.error("Failed to generate dynamic datapack at runtime: {}", e.getMessage());
        }
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        Path outputFolder = packOutput.getOutputFolder();
        List<CompletableFuture<?>> futures = new ArrayList<>();

        try {
            HolderLookup.Provider provider = completableFuture.join();
            HolderLookup.RegistryLookup<NoiseGeneratorSettings> noiseRegistry = provider.lookupOrThrow(Registries.NOISE_SETTINGS);

            RegistryOps<JsonElement> ops = provider.createSerializationContext(JsonOps.INSTANCE);
            NoiseGeneratorSettings overworldNoiseSettings = noiseRegistry.getOrThrow(NoiseGeneratorSettings.OVERWORLD).value();

            double baselineScale = CustomTerrainSettings.DEFAULT_BIOME_SCALE;
            double baselineOceanDepth = CustomTerrainSettings.DEFAULT_OCEAN_DEPTH;
            Map<ResourceKey<DensityFunction>, Double> scaledFunctions = getScaledOverworldFunctions(
                    baselineScale,
                    baselineScale,
                    baselineScale
            );

            for (Map.Entry<ResourceKey<DensityFunction>, Double> entry : scaledFunctions.entrySet()) {
                JsonObject modified = getModifiedSimpleDensityFunction(provider, ops, entry.getKey(), entry.getValue());
                Path functionPath = resolveResourcePath(outputFolder, Registries.DENSITY_FUNCTION, entry.getKey().identifier());

                futures.add(DataProvider.saveStable(cache, modified, functionPath));
            }

            JsonObject offset = getModifiedOffsetDensityFunction(
                    provider,
                    ops,
                    overworldNoiseSettings.seaLevel(),
                    baselineScale,
                    baselineOceanDepth
            );
            final Path offsetPath = resolveResourcePath(outputFolder, Registries.DENSITY_FUNCTION, offsetKey.identifier());

            futures.add(DataProvider.saveStable(cache, offset, offsetPath));
            modifyTrees(provider, outputFolder, ops, cache, futures);
        } catch (Exception e) {
            SharedConstantsSD.LOGGER.error("Failed to execute datagen tasks: {}", e.getMessage());
        }

        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]));
    }

    @Override
    public String getName() {
        return "World Generation";
    }

    public static class BiomeModifier {
        private static final Vector3f SKY_COLOR_DARK = ARGB.vector3fFromRGB24(0x677AA1);
        private static final Vector3f FOG_COLOR_DARK = ARGB.vector3fFromRGB24(0x8495B8);
        private static final Vector3f FOG_COLOR_SOGGY = ARGB.vector3fFromRGB24(0xCAE8E6);

        public static void run() {
            SharedConstantsSD.LOGGER.debug("Modifying world generation...");
            FeatureUtilsSD.registration();
            SpawnPlacementsSD.registration();
            modifyFog();
            modifySwampLike();
            modifyForestLike();
            modifyPlainsLike();
            modifySavannaLike();
            modifyCold();
            modifyWarm();
            modifyOcean();
        }

        private static void modifySwampLike() {
            final Vector3f SKY_COLOR = ARGB.vector3fFromRGB24(0xD4E2FA);
            final Identifier mangroveSwampAtmosphere = IdentifierSD.identifier("mangrove_swamp_atmosphere");
            final Identifier swampAtmosphere = IdentifierSD.identifier("swamp_atmosphere");
            final Identifier swampFrogWeight = IdentifierSD.identifier("swamp_frog_weight");

            BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.SWAMP), GenerationStep.Decoration.VEGETAL_DECORATION, AquaticPlacementsSD.REEDS);
            BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.SWAMP), GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacementsSD.PERSE_WILDFLOWERS_SWAMP);
            BiomeModifications.create(swampAtmosphere).add(ModificationPhase.REPLACEMENTS, BiomeSelectors.includeByKey(Biomes.SWAMP),
                    (_, biomeModificationContext) -> {
                        biomeModificationContext.getAttributes().set(EnvironmentAttributes.SKY_COLOR, SKY_COLOR);
                        biomeModificationContext.getAttributes().set(EnvironmentAttributes.FOG_COLOR, FOG_COLOR_SOGGY);

                    });
            BiomeModifications.create(swampFrogWeight).add(ModificationPhase.REPLACEMENTS, BiomeSelectors.includeByKey(Biomes.SWAMP),
                    (_, biomeModificationContext) -> {
                        biomeModificationContext.getMobSpawnSettings().removeSpawnsOfEntityType(EntityTypes.FROG);
                        biomeModificationContext.getMobSpawnSettings().addSpawn(EntityTypes.FROG, 14, new UniformInt(2, 5));
                    });
            BiomeModifications.create(mangroveSwampAtmosphere).add(ModificationPhase.REPLACEMENTS, BiomeSelectors.includeByKey(Biomes.MANGROVE_SWAMP),
                    (_, biomeModificationContext) -> biomeModificationContext.getAttributes().set(EnvironmentAttributes.SKY_COLOR, SKY_COLOR));
        }

        private static void modifyForestLike() {
            final Identifier patchBirchGrass = IdentifierSD.identifier("patch_birch_grass");
            final Identifier darkForestAtmosphere = IdentifierSD.identifier("dark_forest_atmosphere");

            BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.DAPPLED_FOREST), GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacementsSD.PERSE_WILDFLOWERS_DAPPLED_FOREST);
            BiomeModifications.create(patchBirchGrass)
                    .add(ModificationPhase.REPLACEMENTS, BiomeSelectors.includeByKey(Biomes.BIRCH_FOREST, Biomes.OLD_GROWTH_BIRCH_FOREST), (_, biomeModificationContext) -> {
                        biomeModificationContext.getGenerationSettings().removeFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_GRASS_FOREST);
                        biomeModificationContext.getGenerationSettings().removeFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.WILDFLOWERS_BIRCH_FOREST);
                        biomeModificationContext.getGenerationSettings().addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacementsSD.PATCH_GRASS_BIRCH_FOREST);
                        biomeModificationContext.getGenerationSettings().addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacementsSD.WILDFLOWERS_BIRCH_FOREST);
                    });
            BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.DARK_FOREST, Biomes.FOREST), GenerationStep.Decoration.LOCAL_MODIFICATIONS, MiscOverworldPlacementsSD.FOREST_ROCK_SPARSE);
            BiomeModifications.create(darkForestAtmosphere).add(ModificationPhase.REPLACEMENTS, BiomeSelectors.includeByKey(Biomes.DARK_FOREST),
                    (_, biomeModificationContext) -> {
                        biomeModificationContext.getAttributes().set(EnvironmentAttributes.SKY_COLOR, SKY_COLOR_DARK);
                        biomeModificationContext.getAttributes().set(EnvironmentAttributes.FOG_COLOR, FOG_COLOR_DARK);
                    });
            BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.FOREST), MobCategory.CREATURE, EntityTypes.RABBIT, 6, 3, 4);
        }

        private static void modifyPlainsLike() {
            final Identifier wildflowersMeadow = IdentifierSD.identifier("wildflowers_meadow");

            BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.PLAINS), MobCategory.CREATURE, EntityTypes.RABBIT, 10, 4, 6);
            BiomeModifications.create(wildflowersMeadow).add(ModificationPhase.REPLACEMENTS, BiomeSelectors.includeByKey(Biomes.MEADOW),
                    (_, biomeModificationContext) -> {
                        biomeModificationContext.getGenerationSettings().removeFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.WILDFLOWERS_MEADOW);
                        biomeModificationContext.getGenerationSettings().addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacementsSD.WILDFLOWERS_MEADOW);
                    });
        }

        private static void modifySavannaLike() {
            BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.SAVANNA, Biomes.SAVANNA_PLATEAU, Biomes.WINDSWEPT_SAVANNA), GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacementsSD.BAOBAB);
        }

        private static void modifyCold() {
            BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.SNOWY_BEACH, Biomes.GROVE, Biomes.SNOWY_TAIGA), MobCategory.MONSTER, EntityTypes.STRAY, 100, 4, 4);
            BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.SNOWY_BEACH, Biomes.GROVE, Biomes.SNOWY_TAIGA), MobCategory.MONSTER, EntityTypes.FROSTBITE, 95, 4, 4);
        }

        private static void modifyWarm() {
            BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.BADLANDS, Biomes.ERODED_BADLANDS), MobCategory.MONSTER, EntityTypes.PARCHED, 100, 4, 4);
            BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.BADLANDS, Biomes.ERODED_BADLANDS), MobCategory.MONSTER, EntityTypes.HUSK, 95, 4, 4);
        }

        private static void modifyFog() {
            final Identifier fogDistance = IdentifierSD.identifier("fog_distance");

            BiomeModifications.create(fogDistance)
                    .add(ModificationPhase.REPLACEMENTS, BiomeSelectors.tag(BiomeTagsSD.IS_FOGGY),
                        ((_, biomeModificationContext) -> {
                            biomeModificationContext.getAttributes().set(EnvironmentAttributes.FOG_START_DISTANCE, 16.0F);
                            biomeModificationContext.getAttributes().set(EnvironmentAttributes.FOG_END_DISTANCE, 64.0F);
                        })
                    )
                    .add(ModificationPhase.REPLACEMENTS, BiomeSelectors.tag(BiomeTagsSD.IS_VERY_FOGGY),
                            ((_, biomeModificationContext) -> {
                                biomeModificationContext.getAttributes().set(EnvironmentAttributes.FOG_START_DISTANCE, 8.0F);
                                biomeModificationContext.getAttributes().set(EnvironmentAttributes.FOG_END_DISTANCE, 32.0F);
                            })
                    )
                    .add(ModificationPhase.REPLACEMENTS, BiomeSelectors.tag(BiomeTagsSD.IS_SLIGHTLY_FOGGY),
                            ((_, biomeModificationContext) -> {
                                biomeModificationContext.getAttributes().set(EnvironmentAttributes.FOG_START_DISTANCE, 64.0F);
                                biomeModificationContext.getAttributes().set(EnvironmentAttributes.FOG_END_DISTANCE, 256.0F);
                            })
                    );
        }

        private static void modifyOcean() {
            BiomeModifications.addSpawn(BiomeSelectors.tag(BiomeTags.IS_OCEAN), MobCategory.MONSTER, EntityTypesSD.SUNKEN, 4, 1, 1);
        }
    }
}