package spolii.simplemobgrinding.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class MobFanBlock extends DirectionalBlock {
    public static final MapCodec<MobFanBlock> CODEC = simpleCodec(MobFanBlock::new);
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    private static final int PUSH_RANGE = 6;
    private static final double PUSH_STRENGTH = 0.14;

    public MobFanBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(POWERED, false));
    }

    @Override
    protected MapCodec<? extends DirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction lookDir = context.getNearestLookingDirection().getOpposite();
        boolean powered = context.getLevel().hasNeighborSignal(context.getClickedPos());
        return this.defaultBlockState()
                .setValue(FACING, lookDir)
                .setValue(POWERED, powered);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!level.isClientSide && state.getValue(POWERED)) {
            level.scheduleTick(pos, this, 2);
        }
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock,
            BlockPos neighborPos, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighborBlock, neighborPos, movedByPiston);
        if (level.isClientSide) {
            return;
        }

        boolean hasSignal = level.hasNeighborSignal(pos);
        boolean isPowered = state.getValue(POWERED);
        if (hasSignal != isPowered) {
            BlockState updated = state.setValue(POWERED, hasSignal);
            level.setBlock(pos, updated, Block.UPDATE_ALL);
            if (hasSignal) {
                level.scheduleTick(pos, this, 2);
            }
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(POWERED)) {
            return;
        }

        Direction dir = state.getValue(FACING);
        int clearDistance = computeClearDistance(level, pos, dir);
        if (clearDistance > 0) {
            pushEntities(level, pos, dir, clearDistance);
            spawnWindParticles(level, pos, dir, clearDistance, random);
        }

        level.scheduleTick(pos, this, 2);
    }

    private int computeClearDistance(ServerLevel level, BlockPos origin, Direction dir) {
        int distance = 0;
        for (int step = 1; step <= PUSH_RANGE; step++) {
            BlockPos checkPos = origin.relative(dir, step);
            BlockState checkState = level.getBlockState(checkPos);
            if (!checkState.getCollisionShape(level, checkPos).isEmpty()
                    && checkState.isCollisionShapeFullBlock(level, checkPos)) {
                break;
            }
            distance = step;
        }
        return distance;
    }

    private void pushEntities(ServerLevel level, BlockPos origin, Direction dir, int distance) {
        BlockPos start = origin.relative(dir, 1);
        BlockPos end = origin.relative(dir, distance);

        double minX = Math.min(start.getX(), end.getX());
        double minY = Math.min(start.getY(), end.getY());
        double minZ = Math.min(start.getZ(), end.getZ());
        double maxX = Math.max(start.getX(), end.getX()) + 1.0;
        double maxY = Math.max(start.getY(), end.getY()) + 1.0;
        double maxZ = Math.max(start.getZ(), end.getZ()) + 1.0;

        AABB streamBox = new AABB(minX, minY, minZ, maxX, maxY, maxZ);
        List<Entity> targets = level.getEntities((Entity) null, streamBox, entity -> {
            if (!entity.isAlive() || entity.isSpectator()) {
                return false;
            }
            if (entity instanceof Player player && player.isCreative()) {
                return false;
            }
            return entity instanceof LivingEntity || entity instanceof ItemEntity;
        });

        Vec3 pushVec = new Vec3(dir.getStepX(), dir.getStepY(), dir.getStepZ()).scale(PUSH_STRENGTH);
        for (Entity entity : targets) {
            entity.push(pushVec.x, pushVec.y, pushVec.z);
            entity.hurtMarked = true;
            if (dir.getStepY() > 0) {
                entity.fallDistance = 0.0F;
            }
        }
    }

    private void spawnWindParticles(ServerLevel level, BlockPos origin, Direction dir, int distance,
            RandomSource random) {
        if (random.nextFloat() > 0.4F) {
            return;
        }
        int step = 1 + random.nextInt(Math.max(1, distance));
        BlockPos pPos = origin.relative(dir, step);
        double x = pPos.getX() + 0.2 + random.nextDouble() * 0.6;
        double y = pPos.getY() + 0.2 + random.nextDouble() * 0.6;
        double z = pPos.getZ() + 0.2 + random.nextDouble() * 0.6;

        level.sendParticles(
                ParticleTypes.CLOUD,
                x, y, z,
                1,
                dir.getStepX() * 0.15,
                dir.getStepY() * 0.15,
                dir.getStepZ() * 0.15,
                0.02);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }
}