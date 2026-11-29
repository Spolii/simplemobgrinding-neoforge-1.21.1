package spolii.simplemobgrinding.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SpikeBlock extends Block {
    private final float damageAmount;
    private final int damageIntervalTicks;

    // Visual outline matching the 1px base plate and stepped spikes up to 8px high
    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0),
            // Tier 1 (1..3 px)
            Block.box(9.0, 1.0, 1.0, 15.0, 3.0, 7.0),
            Block.box(1.0, 1.0, 9.0, 7.0, 3.0, 15.0),
            Block.box(9.0, 1.0, 9.0, 15.0, 3.0, 15.0),
            Block.box(1.0, 1.0, 1.0, 7.0, 3.0, 7.0),
            // Tier 2 (3..5 px)
            Block.box(10.0, 3.0, 2.0, 14.0, 5.0, 6.0),
            Block.box(2.0, 3.0, 10.0, 6.0, 5.0, 14.0),
            Block.box(10.0, 3.0, 10.0, 14.0, 5.0, 14.0),
            Block.box(2.0, 3.0, 2.0, 6.0, 5.0, 6.0),
            // Tier 3 (5..6 px)
            Block.box(11.0, 5.0, 3.0, 13.0, 6.0, 5.0),
            Block.box(3.0, 5.0, 11.0, 5.0, 6.0, 13.0),
            Block.box(11.0, 5.0, 11.0, 13.0, 6.0, 13.0),
            Block.box(3.0, 5.0, 3.0, 5.0, 6.0, 5.0),
            // Tips (6..8 px)
            Block.box(11.5, 6.0, 3.5, 12.5, 8.0, 4.5),
            Block.box(3.5, 6.0, 11.5, 4.5, 8.0, 12.5),
            Block.box(11.5, 6.0, 11.5, 12.5, 8.0, 12.5),
            Block.box(3.5, 6.0, 3.5, 4.5, 8.0, 4.5)
    );

    // Slightly inset collision shape so mobs/items can overlap or get pushed across smoothly
    private static final VoxelShape COLLISION_SHAPE = Shapes.join(
            Block.box(1.0, 0.0, 1.0, 15.0, 4.0, 15.0),
            Block.box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0),
            BooleanOp.OR
    );

    public SpikeBlock(Properties properties, float damageAmount, int damageIntervalTicks) {
        super(properties);
        this.damageAmount = damageAmount;
        this.damageIntervalTicks = damageIntervalTicks;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return COLLISION_SHAPE;
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (level.isClientSide) {
            return;
        }
        if (!(entity instanceof LivingEntity living)) {
            return;
        }
        if (living instanceof Player player && (player.isCreative() || player.isSpectator())) {
            return;
        }
        if (living.invulnerableTime > 0) {
            return;
        }

        living.hurt(level.damageSources().cactus(), this.damageAmount);
        if (this.damageIntervalTicks > 0) {
            living.invulnerableTime = Math.max(living.invulnerableTime, this.damageIntervalTicks);
        }
    }
}