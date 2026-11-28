package spolii.simplemobgrinding;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import spolii.simplemobgrinding.recipe.MutagenicFeedRecipe;

public class ModRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, SimpleMobGrinding.MODID);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<MutagenicFeedRecipe>> MUTAGENIC_FEED_SERIALIZER =
            SERIALIZERS.register("mutagenic_feed", () -> new SimpleCraftingRecipeSerializer<>(MutagenicFeedRecipe::new));

    public static void register(IEventBus eventBus) {
        SERIALIZERS.register(eventBus);
    }
}