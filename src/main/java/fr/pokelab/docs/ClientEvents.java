package fr.pokelab.docs;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
@EventBusSubscriber(modid=DatabaseMod.ID,value=Dist.CLIENT)
public final class ClientEvents {
 @SubscribeEvent public static void onBlock(PlayerInteractEvent.RightClickBlock e){
 if(!e.getLevel().isClientSide||e.getHand()!=InteractionHand.MAIN_HAND)return;
 BlockState s=e.getLevel().getBlockState(e.getPos());
 if(s.getBlock() instanceof DisplayBlock){
 e.setCancellationResult(InteractionResult.SUCCESS);e.setCanceled(true);
 Minecraft mc=Minecraft.getInstance();if(mc.screen!=null)return;
 if(e.getEntity().isShiftKeyDown())mc.setScreen(new DisplaySettings(e.getPos(),s.getValue(DisplayBlock.DOC),s.getValue(DisplayBlock.AUTO)));
 else mc.setScreen(new PosterScreen(new LibraryScreen(),Catalog.DOCS,s.getValue(DisplayBlock.DOC)-1));
 }else if(s.getBlock() instanceof TerminalBlock||e.getItemStack().is(DatabaseMod.TABLET.get())){
 e.setCancellationResult(InteractionResult.SUCCESS);e.setCanceled(true);open();}
 }
 @SubscribeEvent public static void onItem(PlayerInteractEvent.RightClickItem e){
 if(!e.getLevel().isClientSide||e.getHand()!=InteractionHand.MAIN_HAND||!e.getItemStack().is(DatabaseMod.TABLET.get()))return;
 e.setCancellationResult(InteractionResult.SUCCESS);e.setCanceled(true);open();
 }
 private static void open(){Minecraft mc=Minecraft.getInstance();if(mc.screen==null)mc.setScreen(new LibraryScreen());}
}
