package fr.pokelab.docs;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.network.handling.IPayloadContext;
public record DisplayLockPacket(BlockPos pos,boolean rear,boolean locked) implements CustomPacketPayload{
 public static final Type<DisplayLockPacket> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(DatabaseMod.ID,"display_lock"));
 public static final StreamCodec<RegistryFriendlyByteBuf,DisplayLockPacket> CODEC=new StreamCodec<>(){
  public DisplayLockPacket decode(RegistryFriendlyByteBuf b){return new DisplayLockPacket(b.readBlockPos(),b.readBoolean(),b.readBoolean());}
  public void encode(RegistryFriendlyByteBuf b,DisplayLockPacket p){b.writeBlockPos(p.pos());b.writeBoolean(p.rear());b.writeBoolean(p.locked());}
 };
 public Type<? extends CustomPacketPayload> type(){return TYPE;}
 public static void handle(DisplayLockPacket p,IPayloadContext c){c.enqueueWork(()->{
  if(!(c.player() instanceof ServerPlayer player)||player.isSpectator()||!player.mayBuild())return;
  var l=player.serverLevel();var pos=p.pos();
  if(!l.hasChunkAt(pos)||player.distanceToSqr(pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5)>36||!l.mayInteract(player,pos))return;
  var s=l.getBlockState(pos);if(!(s.getBlock() instanceof DisplayBlock block)||(block.mounted()&&p.rear()))return;
  var base=DisplayBlock.anchor(pos,s);if(!l.hasChunkAt(base)||!l.mayInteract(player,base))return;
  var bs=l.getBlockState(base);
  if(bs.getBlock()!=block||bs.getValue(DisplayBlock.PART)!=0)return;
  if(!(l.getBlockEntity(base) instanceof DisplayConfig cfg))return;
  cfg.locked(p.rear(),p.locked());if(p.locked()){var state=cfg.terminal(p.rear()).copy();state.page=0;cfg.terminal(p.rear(),state);}
  l.sendBlockUpdated(base,bs,bs,Block.UPDATE_CLIENTS);
 });}
}