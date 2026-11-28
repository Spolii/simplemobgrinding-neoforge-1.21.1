package spolii.simplemobgrinding.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.TooltipFlag;
import spolii.simplemobgrinding.ModDataComponents;
import spolii.simplemobgrinding.ModTags;

import java.util.List;

public class MutagenicFeedItem extends Item {
    public MutagenicFeedItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target,
            InteractionHand hand) {
        if (!(target instanceof Chicken chicken) || chicken.isBaby()) {
            return InteractionResult.PASS;
        }

        ResourceLocation mobId = stack.get(ModDataComponents.STORED_MOB.get());
        if (mobId == null) {
            return InteractionResult.PASS;
        }

        EntityType<?> entityType = BuiltInRegistries.ENTITY_TYPE.get(mobId);
        SpawnEggItem spawnEgg = SpawnEggItem.byId(entityType);
        if (spawnEgg == null || entityType.is(ModTags.UNSWABBABLE)) {
            return InteractionResult.FAIL;
        }

        if (!player.level().isClientSide && player.level() instanceof ServerLevel serverLevel) {
            chicken.spawnAtLocation(new ItemStack(spawnEgg));

            // particles
            serverLevel.sendParticles(
                    new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.FEATHER)),
                    chicken.getX(), chicken.getY() + 0.45, chicken.getZ(),
                    32, 0.35, 0.35, 0.35, 0.16);
            serverLevel.sendParticles(
                    ParticleTypes.POOF,
                    chicken.getX(), chicken.getY() + 0.45, chicken.getZ(),
                    24, 0.4, 0.35, 0.4, 0.07);
            serverLevel.sendParticles(
                    ParticleTypes.WITCH,
                    chicken.getX(), chicken.getY() + 0.5, chicken.getZ(),
                    16, 0.3, 0.3, 0.3, 0.05);

            serverLevel.playSound(null, chicken.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(),
                    SoundSource.NEUTRAL, 0.55F, 0.85F);
            serverLevel.playSound(null, chicken.blockPosition(), SoundEvents.CHICKEN_HURT, SoundSource.NEUTRAL, 1.0F,
                    1.15F);
            serverLevel.playSound(null, chicken.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.NEUTRAL,
                    0.9F, 0.7F);

            chicken.discard();

            if (!player.getAbilities().instabuild) {
                if (stack.getCount() == 1) {
                    player.setItemInHand(hand, ItemStack.EMPTY);
                } else {
                    stack.shrink(1);
                }
            }
        }

        return InteractionResult.sidedSuccess(player.level().isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents,
            TooltipFlag tooltipFlag) {
        ResourceLocation mobId = stack.get(ModDataComponents.STORED_MOB.get());
        if (mobId != null) {
            EntityType<?> entityType = BuiltInRegistries.ENTITY_TYPE.get(mobId);
            tooltipComponents.add(Component.literal("Target Mob: ")
                    .withStyle(ChatFormatting.GRAY)
                    .append(entityType.getDescription().copy().withStyle(ChatFormatting.GREEN)));
        }
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    }
}