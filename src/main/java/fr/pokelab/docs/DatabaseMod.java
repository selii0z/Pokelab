package fr.pokelab.docs;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.*;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
@Mod(DatabaseMod.ID)
public final class DatabaseMod {
 public static final String ID="pokelabdocs";
 public static final DeferredRegister.Blocks BLOCKS=DeferredRegister.createBlocks(ID);
 public static final DeferredRegister.Items ITEMS=DeferredRegister.createItems(ID);
 public static final DeferredBlock<TerminalBlock> DESK=BLOCKS.register("desk_terminal",()->new TerminalBlock(BlockBehaviour.Properties.of().strength(2).noOcclusion(),false));
 public static final DeferredBlock<TerminalBlock> KIOSK=BLOCKS.register("kiosk",()->new TerminalBlock(BlockBehaviour.Properties.of().strength(2).noOcclusion(),true));
 public static final DeferredBlock<TerminalBlock> WALL=BLOCKS.register("wall_screen",()->new TerminalBlock(BlockBehaviour.Properties.of().strength(2).noOcclusion(),2));
 public static final DeferredItem<BlockItem> WALL_ITEM=ITEMS.registerSimpleBlockItem("wall_screen",WALL);
 public static final DeferredItem<BlockItem> DESK_ITEM=ITEMS.registerSimpleBlockItem("desk_terminal",DESK);
 public static final DeferredItem<BlockItem> KIOSK_ITEM=ITEMS.registerSimpleBlockItem("kiosk",KIOSK);
 public static final DeferredItem<Item> TABLET=ITEMS.register("tablet",()->new Item(new Item.Properties().stacksTo(1)));
 public DatabaseMod(IEventBus bus){BLOCKS.register(bus);ITEMS.register(bus);bus.addListener(this::tabs);}
 private void tabs(BuildCreativeModeTabContentsEvent e){if(e.getTabKey()==CreativeModeTabs.FUNCTIONAL_BLOCKS){e.accept(DESK_ITEM.get());e.accept(KIOSK_ITEM.get());e.accept(TABLET.get());e.accept(WALL_ITEM.get());}}
}
