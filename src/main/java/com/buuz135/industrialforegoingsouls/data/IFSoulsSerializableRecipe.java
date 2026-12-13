package com.buuz135.industrialforegoingsouls.data;

import net.neoforged.neoforge.common.crafting.SizedIngredient;

import com.buuz135.industrial.recipe.LaserDrillOreRecipe;
import com.buuz135.industrial.recipe.LaserDrillRarity;
import com.buuz135.industrialforegoingsouls.IndustrialForegoingSouls;
import com.buuz135.industrialforegoingsouls.tag.SoulTags;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.criterion.RecipeUnlockedTrigger;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Items;

import java.util.List;

public class IFSoulsSerializableRecipe {

    public static void init(RecipeOutput output) {
        var biomeRarity = new LaserDrillRarity.BiomeRarity(List.of(SoulTags.Biomes.DEEP_DARK), List.of());
        var dimensionRarity = new LaserDrillRarity.DimensionRarity(List.of(), List.of());
        var laser = new LaserDrillOreRecipe(SizedIngredient.of(Items.ECHO_SHARD, 1), 11, new LaserDrillRarity(biomeRarity, dimensionRarity, -64, 20, 1));
        var id = Identifier.fromNamespaceAndPath(IndustrialForegoingSouls.MOD_ID, "laser_drill_ore/echo_shard");
        var recipeKey = ResourceKey.create(Registries.RECIPE, id);
        AdvancementHolder advancementHolder = output.advancement()
                .addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(recipeKey))
                .rewards(AdvancementRewards.Builder.recipe(recipeKey))
                .requirements(AdvancementRequirements.Strategy.OR)
                .build(id);
        output.accept(recipeKey, laser, advancementHolder);
    }
}
