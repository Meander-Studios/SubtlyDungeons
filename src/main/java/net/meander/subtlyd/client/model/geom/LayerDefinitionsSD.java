package net.meander.subtlyd.client.model.geom;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.meander.subtlyd.SharedConstantsSD;
import net.meander.subtlyd.client.model.monster.skeleton.SunkenModel;
import net.meander.subtlyd.client.model.object.equipment.HeavyShieldModel;
import net.meander.subtlyd.client.model.object.equipment.QuiverModel;
import net.meander.subtlyd.client.model.object.tent.TentModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.LayerDefinitions;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.ArmorModelSet;

import java.util.Map;

/**
 * @see net.minecraft.client.model.geom.LayerDefinitions
 */
public class LayerDefinitionsSD {
    private static final Map<ModelLayerLocation, ModelLayerRegistry.TexturedLayerDefinitionProvider> DEFINITIONS = new Object2ObjectOpenHashMap<>();

    private static void register(ModelLayerLocation layer, ModelLayerRegistry.TexturedLayerDefinitionProvider provider) {
        if (DEFINITIONS.put(layer, provider) != null) {
            throw new IllegalStateException("Duplicate layer definition for " + layer);
        }
    }

    public static void registration() {
        SharedConstantsSD.LOGGER.debug("Registering model layers...");

        ArmorModelSet<LayerDefinition> humanoidArmor = HumanoidModel.createArmorMeshSet(LayerDefinitions.INNER_ARMOR_DEFORMATION, LayerDefinitions.OUTER_ARMOR_DEFORMATION).map(mesh ->
                LayerDefinition.create(mesh, 64, 32)
        );

        register(ModelLayersSD.TENT, TentModel::createBodyLayer);
        register(ModelLayersSD.HEAVY_SHIELD, HeavyShieldModel::createLayer);
        register(ModelLayersSD.QUIVER, QuiverModel::createBodyLayer);
        register(ModelLayersSD.SUNKEN, SunkenModel::createBodyLayer);
        register(ModelLayersSD.SUNKEN_ARMOR.head(), humanoidArmor::head);
        register(ModelLayersSD.SUNKEN_ARMOR.chest(), humanoidArmor::chest);
        register(ModelLayersSD.SUNKEN_ARMOR.legs(), humanoidArmor::legs);
        register(ModelLayersSD.SUNKEN_ARMOR.feet(), humanoidArmor::feet);
        DEFINITIONS.forEach(ModelLayerRegistry::registerModelLayer);
    }
}