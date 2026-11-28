package spolii.simplemobgrinding.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import spolii.simplemobgrinding.ModDataComponents;

import java.util.List;

public class UsedMobSwabItem extends Item {
    public UsedMobSwabItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        ResourceLocation mobId = stack.get(ModDataComponents.STORED_MOB.get());
        if (mobId != null) {
            EntityType<?> entityType = BuiltInRegistries.ENTITY_TYPE.get(mobId);
            tooltipComponents.add(Component.literal("DNA: ")
                    .withStyle(ChatFormatting.GRAY)
                    .append(entityType.getDescription().copy().withStyle(ChatFormatting.GREEN)));
        }
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    }
}