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
 var base=DisplayBlock.anchor(e.getPos(),s);
 DisplayConfig cfg=e.getLevel().getBlockEntity(base) instanceof DisplayConfig d?d:null;
 var facing=s.getValue(DisplayBlock.FACING);
 var clicked=e.getHitVec().getDirection();
 boolean rear=clicked==facing.getOpposite()||(clicked!=facing&&((e.getEntity().getX()-(e.getPos().getX()+.5))*facing.getStepX()+(e.getEntity().getZ()-(e.getPos().getZ()+.5))*facing.getStepZ()<0));
 mc.setScreen(new TerminalScreen(e.getPos(),((DisplayBlock)s.getBlock()).mounted()?false:rear));
 }else if(s.getBlock() instanceof TerminalBlock||e.getItemStack().is(DatabaseMod.TABLET.get())){
 e.setCancellationResult(InteractionResult.SUCCESS);e.setCanceled(true);open();}
 }
 @SubscribeEvent public static void onItem(PlayerInteractEvent.RightClickItem e){
 if(!e.getLevel().isClientSide||e.getHand()!=InteractionHand.MAIN_HAND||!e.getItemStack().is(DatabaseMod.TABLET.get()))return;
 e.setCancellationResult(InteractionResult.SUCCESS);e.setCanceled(true);open();
 }
 private static void open(){Minecraft mc=Minecraft.getInstance();if(mc.screen==null)mc.setScreen(new LibraryScreen());}
}
