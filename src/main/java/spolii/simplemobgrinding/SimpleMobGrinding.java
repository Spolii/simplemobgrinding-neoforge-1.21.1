package spolii.simplemobgrinding;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.common.NeoForge;

@Mod(SimpleMobGrinding.MODID)
public class SimpleMobGrinding {
    public static final String MODID = "simplemobgrinding";
    public static final Logger LOGGER = LogUtils.getLogger();

    public SimpleMobGrinding(IEventBus modEventBus, ModContainer modContainer) {
        ModDataComponents.register(modEventBus);
        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModRecipes.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ChickenMutationHandler.ATTACHMENTS.register(modEventBus);

        NeoForge.EVENT_BUS.register(ChickenMutationHandler.class);
    }
}