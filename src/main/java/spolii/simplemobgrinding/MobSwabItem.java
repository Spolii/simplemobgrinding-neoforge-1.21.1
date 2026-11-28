package spolii.simplemobgrinding;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;

public class MobSwabItem extends Item {
    public MobSwabItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (target instanceof Player) {
            return InteractionResult.PASS;
        }

        if (target.getType().is(ModTags.UNSWABBABLE) || SpawnEggItem.byId(target.getType()) == null) {
            if (!player.level().isClientSide) {
                player.displayClientMessage(Component.literal("Cannot collect DNA from this mob!").withStyle(ChatFormatting.RED), true);
            }
            return InteractionResult.FAIL;
        }

        if (!player.level().isClientSide) {
            ResourceLocation mobId = BuiltInRegistries.ENTITY_TYPE.getKey(target.getType());
            ItemStack usedSwab = new ItemStack(ModItems.USED_MOB_SWAB.get());
            usedSwab.set(ModDataComponents.STORED_MOB.get(), mobId);

            if (player.getAbilities().instabuild) {
                if (!player.getInventory().contains(usedSwab)) {
                    player.getInventory().add(usedSwab);
                }
            } else if (stack.getCount() == 1) {
                // DO NOT CHANGE stack.shrink(1) here, or Player#interactOn will see an empty stack and clear the hand. !!!
                player.setItemInHand(hand, usedSwab);
            } else {
                stack.shrink(1);
                if (!player.getInventory().add(usedSwab)) {
                    player.drop(usedSwab, false);
                }
            }

            player.level().playSound(null, target.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.8F, 1.2F);
        }

        return InteractionResult.sidedSuccess(player.level().isClientSide);
    }
}