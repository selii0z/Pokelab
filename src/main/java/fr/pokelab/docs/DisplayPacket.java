package fr.pokelab.docs;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
public record DisplayPacket(BlockPos pos,int doc,int mode,int category,int seconds,int brightness,long mask) implements CustomPacketPayload {
 public static final Type<DisplayPacket> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(DatabaseMod.ID,"configure_display"));
 public static final StreamCodec<RegistryFriendlyByteBuf,DisplayPacket> CODEC=new StreamCodec<>(){
 public DisplayPacket decode(RegistryFriendlyByteBuf b){return new DisplayPacket(b.readBlockPos(),b.readVarInt(),b.readVarInt(),b.readVarInt(),b.readVarInt(),b.readVarInt(),b.readLong());}
 public void encode(RegistryFriendlyByteBuf b,DisplayPacket p){b.writeBlockPos(p.pos());b.writeVarInt(p.doc());b.writeVarInt(p.mode());b.writeVarInt(p.category());b.writeVarInt(p.seconds());b.writeVarInt(p.brightness());b.writeLong(p.mask());}
 };
 @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
 public static void register(RegisterPayloadHandlersEvent e){e.registrar("5").playToServer(TYPE,CODEC,DisplayPacket::handle);}
 private static void handle(DisplayPacket p,IPayloadContext c){c.enqueueWork(()->{
 if(!(c.player() instanceof ServerPlayer player)||player.isSpectator()||!Catalog.validId(p.doc()))return;
 ServerLevel l=player.serverLevel();BlockPos pos=p.pos();
 if(!l.hasChunkAt(pos)||player.distanceToSqr(pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5)>36||!l.mayInteract(player,pos)||!player.mayBuild())return;
 BlockState s=l.getBlockState(pos);if(s.getBlock() instanceof DisplayBlock display)display.configure(l,pos,s,p.doc(),p.mode(),p.category(),p.seconds(),p.brightness(),p.mask());
 });}
}
