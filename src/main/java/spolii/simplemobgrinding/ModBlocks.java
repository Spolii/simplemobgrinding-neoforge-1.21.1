package spolii.simplemobgrinding;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import spolii.simplemobgrinding.block.MobFanBlock;
import spolii.simplemobgrinding.block.SpikeBlock;
import spolii.simplemobgrinding.block.XpBlock;
import spolii.simplemobgrinding.block.XpCollectorBlock;
import net.minecraft.world.level.material.PushReaction;

public class ModBlocks {
        public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(SimpleMobGrinding.MODID);

        public static final DeferredBlock<SpikeBlock> IRON_SPIKE = BLOCKS.register(
                        "iron_spike",
                        () -> new SpikeBlock(
                                        BlockBehaviour.Properties.of()
                                                        .strength(3.0F, 6.0F)
                                                        .sound(SoundType.METAL)
                                                        .requiresCorrectToolForDrops()
                                                        .noOcclusion(),
                                        4.0F,
                                        10));

        public static final DeferredBlock<MobFanBlock> MOB_FAN = BLOCKS.register(
                        "mob_fan",
                        () -> new MobFanBlock(
                                        BlockBehaviour.Properties.of()
                                                        .strength(3.0F, 6.0F)
                                                        .sound(SoundType.METAL)
                                                        .requiresCorrectToolForDrops()));

        public static final DeferredBlock<XpBlock> XP_BLOCK = BLOCKS.register(
                        "xp_block",
                        () -> new XpBlock(
                                        BlockBehaviour.Properties.of()
                                                        .strength(1.5F, 3.0F)
                                                        .sound(SoundType.GLASS)
                                                        .noLootTable()
                                                        .pushReaction(PushReaction.DESTROY),
                                        50));

        public static final DeferredBlock<XpCollectorBlock> XP_COLLECTOR = BLOCKS.register(
                        "xp_collector",
                        () -> new XpCollectorBlock(
                                        BlockBehaviour.Properties.of()
                                                        .strength(3.5F, 50.0F)
                                                        .sound(SoundType.STONE)
                                                        .requiresCorrectToolForDrops()
                                                        .noOcclusion()));

        public static void register(IEventBus eventBus) {
                BLOCKS.register(eventBus);
        }
}