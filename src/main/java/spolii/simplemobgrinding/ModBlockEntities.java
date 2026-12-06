package spolii.simplemobgrinding;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import spolii.simplemobgrinding.blockentity.XpCollectorBlockEntity;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, SimpleMobGrinding.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<XpCollectorBlockEntity>> XP_COLLECTOR =
            BLOCK_ENTITIES.register(
                    "xp_collector",
                    () -> BlockEntityType.Builder.of(
                            XpCollectorBlockEntity::new,
                            ModBlocks.XP_COLLECTOR.get()
                    ).build(null)
            );

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}