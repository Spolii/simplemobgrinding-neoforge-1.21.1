package spolii.simplemobgrinding;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import spolii.simplemobgrinding.block.MobFanBlock;
import spolii.simplemobgrinding.block.SpikeBlock;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(SimpleMobGrinding.MODID);

    public static final DeferredBlock<SpikeBlock> IRON_SPIKE = BLOCKS.register(
            "iron_spike",
            () -> new SpikeBlock(
                    BlockBehaviour.Properties.of()
                            .strength(3.0F, 6.0F)
                            .sound(SoundType.METAL)
                            .requiresCorrectToolForDrops()
                            .noOcclusion(),
                    4.0F,
                    10
            )
    );

    public static final DeferredBlock<MobFanBlock> MOB_FAN = BLOCKS.register(
        "mob_fan",
        () -> new MobFanBlock(
                BlockBehaviour.Properties.of()
                        .strength(3.0F, 6.0F)
                        .sound(SoundType.METAL)
                        .requiresCorrectToolForDrops()
        )
    );

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}