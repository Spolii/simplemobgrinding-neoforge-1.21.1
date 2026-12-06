package spolii.simplemobgrinding;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import spolii.simplemobgrinding.item.UsedMobSwabItem;
import spolii.simplemobgrinding.item.MutagenicFeedItem;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(SimpleMobGrinding.MODID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, SimpleMobGrinding.MODID);

    public static final DeferredItem<Item> MOB_SWAB = ITEMS.register("mob_swab",
            () -> new MobSwabItem(new Item.Properties()));

    public static final DeferredItem<Item> USED_MOB_SWAB = ITEMS.register("used_mob_swab",
            () -> new UsedMobSwabItem(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<Item> MUTAGENIC_FEED = ITEMS.register("mutagenic_feed",
            () -> new MutagenicFeedItem(new Item.Properties().stacksTo(64)));

    public static final DeferredItem<BlockItem> IRON_SPIKE_ITEM = ITEMS.register(
            "iron_spike",
            () -> new BlockItem(ModBlocks.IRON_SPIKE.get(), new Item.Properties())
    );

    public static final DeferredItem<BlockItem> MOB_FAN_ITEM = ITEMS.register(
            "mob_fan",
            () -> new BlockItem(ModBlocks.MOB_FAN.get(), new Item.Properties())
    );

    public static final DeferredItem<BlockItem> XP_BLOCK_ITEM = ITEMS.register(
            "xp_block",
            () -> new BlockItem(ModBlocks.XP_BLOCK.get(), new Item.Properties())
    );

    public static final DeferredItem<BlockItem> XP_COLLECTOR_ITEM = ITEMS.register(
        "xp_collector",
        () -> new BlockItem(ModBlocks.XP_COLLECTOR.get(), new Item.Properties())
    );

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN_TAB = CREATIVE_TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("creativetab.simplemobgrinding.main"))
                    .icon(() -> new ItemStack(MOB_SWAB.get()))
                    .displayItems((params, output) -> {
                        output.accept(MOB_SWAB.get());
                        output.accept(USED_MOB_SWAB.get());
                        output.accept(MUTAGENIC_FEED.get());
                        output.accept(IRON_SPIKE_ITEM.get());
                        output.accept(MOB_FAN_ITEM.get());
                        output.accept(XP_BLOCK_ITEM.get());
                        output.accept(XP_COLLECTOR_ITEM.get());
                    })
                    .build());

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
        CREATIVE_TABS.register(eventBus);
    }
}