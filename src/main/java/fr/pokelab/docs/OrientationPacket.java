package fr.pokelab.docs;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.handling.IPayloadContext;
public record OrientationPacket(BlockPos pos,int tilt,int swivel) implements CustomPacketPayload{
 public static final Type<OrientationPacket> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(DatabaseMod.ID,"mini_orientation"));
 public static final StreamCodec<RegistryFriendlyByteBuf,OrientationPacket> CODEC=new StreamCodec<>(){
 public OrientationPacket decode(RegistryFriendlyByteBuf b){return new OrientationPacket(b.readBlockPos(),b.readVarInt(),b.readVarInt());}
 public void encode(RegistryFriendlyByteBuf b,OrientationPacket p){b.writeBlockPos(p.pos());b.writeVarInt(p.tilt());b.writeVarInt(p.swivel());}
 };
 public Type<? extends CustomPacketPayload> type(){return TYPE;}
 static void handle(OrientationPacket p,IPayloadContext c){c.enqueueWork(()->{
 if(!(c.player() instanceof ServerPlayer player)||player.isSpectator()||!player.mayBuild()||p.tilt()!=MiniGeometry.angle(p.tilt())||p.swivel()!=MiniGeometry.angle(p.swivel()))return;
 var l=player.serverLevel();var pos=p.pos();if(!l.hasChunkAt(pos)||player.distanceToSqr(pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5)>36||!l.mayInteract(player,pos))return;
 var s=l.getBlockState(pos);if(!(s.getBlock() instanceof DisplayBlock block)||block.span()!=6||s.getValue(DisplayBlock.PART)!=0)return;
 if(!(l.getBlockEntity(pos) instanceof DisplayConfig cfg)||cfg.locked(false))return;
 cfg.orientation(p.tilt(),p.swivel());l.sendBlockUpdated(pos,s,s,Block.UPDATE_CLIENTS);
 player.sendSystemMessage(Component.literal("PokéLab : orientation enregistrée."));
 });}
}