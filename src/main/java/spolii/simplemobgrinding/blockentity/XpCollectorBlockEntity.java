package spolii.simplemobgrinding.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import spolii.simplemobgrinding.ModBlockEntities;
import spolii.simplemobgrinding.ModItems;

import java.util.List;

public class XpCollectorBlockEntity extends BlockEntity {
    public static final int XP_PER_BLOCK = 50;
    private static final double RADIUS = 3.5D;
    private static final double PULL_SPEED = 0.25D;
    private static final double COLLECT_DISTANCE = 1.25D;

    private int storedXp = 0;

    public XpCollectorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.XP_COLLECTOR.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, XpCollectorBlockEntity blockEntity) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        if (level.hasNeighborSignal(pos)) {
            return;
        }

        Vec3 center = Vec3.atCenterOf(pos);
        AABB box = new AABB(pos).inflate(RADIUS);
        List<ExperienceOrb> orbs = level.getEntitiesOfClass(ExperienceOrb.class, box, orb -> orb.isAlive() && !orb.isRemoved());

        boolean changed = false;
        for (ExperienceOrb orb : orbs) {
            Vec3 toCollector = center.subtract(orb.position());
            double dist = toCollector.length();
            if (dist <= COLLECT_DISTANCE) {
                blockEntity.storedXp += orb.getValue();
                orb.discard();
                changed = true;
            } else if (dist > 0.001D) {
                Vec3 desiredVel = toCollector.normalize().scale(PULL_SPEED);
                orb.setDeltaMovement(orb.getDeltaMovement().lerp(desiredVel, 0.35D));
                orb.hurtMarked = true;
            }
        }

        while (blockEntity.storedXp >= XP_PER_BLOCK) {
            blockEntity.storedXp -= XP_PER_BLOCK;
            changed = true;
            outputXpBlock(serverLevel, pos.below());
        }

        if (changed) {
            blockEntity.setChanged();
        }
    }

    private static void outputXpBlock(ServerLevel level, BlockPos targetPos) {
        ItemStack stack = new ItemStack(ModItems.XP_BLOCK_ITEM.get(), 1);
        IItemHandler handler = level.getCapability(Capabilities.ItemHandler.BLOCK, targetPos, Direction.UP);

        ItemStack remainder = stack;
        if (handler != null) {
            remainder = ItemHandlerHelper.insertItemStacked(handler, stack, false);
        }

        if (!remainder.isEmpty()) {
            double x = targetPos.getX() + 0.5D;
            double y = targetPos.getY() + 0.5D;
            double z = targetPos.getZ() + 0.5D;
            ItemEntity drop = new ItemEntity(level, x, y, z, remainder);
            drop.setDeltaMovement(0.0D, -0.05D, 0.0D);
            level.addFreshEntity(drop);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("StoredXp", this.storedXp);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.storedXp = tag.getInt("StoredXp");
    }
}