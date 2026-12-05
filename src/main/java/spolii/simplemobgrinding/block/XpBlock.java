package spolii.simplemobgrinding.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class XpBlock extends Block {
    private final int xpAmount;

    public XpBlock(Properties properties, int xpAmount) {
        super(properties);
        this.xpAmount = xpAmount;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!level.isClientSide && !state.is(newState.getBlock()) && level instanceof ServerLevel serverLevel) {
            this.popExperience(serverLevel, pos, this.xpAmount);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}