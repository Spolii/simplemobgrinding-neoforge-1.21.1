package spolii.simplemobgrinding;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;

@Mod(SimpleMobGrinding.MODID)
public class SimpleMobGrinding {
    public static final String MODID = "simplemobgrinding";
    public static final Logger LOGGER = LogUtils.getLogger();

    public SimpleMobGrinding(IEventBus modEventBus, ModContainer modContainer) {
        ModDataComponents.register(modEventBus);
        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModRecipes.register(modEventBus);
    }
}
