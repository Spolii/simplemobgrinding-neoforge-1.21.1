package spolii.simplemobgrinding.recipe;

import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import spolii.simplemobgrinding.ModDataComponents;
import spolii.simplemobgrinding.ModItems;
import spolii.simplemobgrinding.ModRecipes;

public class MutagenicFeedRecipe extends CustomRecipe {
    public MutagenicFeedRecipe(CraftingBookCategory category) {
        super(category);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        boolean hasSwab = false;
        int seedCount = 0;
        boolean hasExp = false;

        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) continue;

            if (stack.is(ModItems.USED_MOB_SWAB.get()) && stack.has(ModDataComponents.STORED_MOB.get())) {
                if (hasSwab) return false;
                hasSwab = true;
            } else if (stack.is(Items.WHEAT_SEEDS)) {
                seedCount++;
            } else if (stack.is(Items.EXPERIENCE_BOTTLE)) {
                if (hasExp) return false;
                hasExp = true;
            } else {
                return false;
            }
        }

        return hasSwab && seedCount == 1 && hasExp;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        ResourceLocation storedMob = null;

        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.is(ModItems.USED_MOB_SWAB.get())) {
                storedMob = stack.get(ModDataComponents.STORED_MOB.get());
                break;
            }
        }

        ItemStack result = new ItemStack(ModItems.MUTAGENIC_FEED.get());
        if (storedMob != null) {
            result.set(ModDataComponents.STORED_MOB.get(), storedMob);
        }
        return result;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 3;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.MUTAGENIC_FEED_SERIALIZER.get();
    }
}