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
public record DisplayPacket(BlockPos pos,int doc,int mode,int category,int seconds,int brightness,long mask,boolean rear,boolean fill,Crop crop) implements CustomPacketPayload {
 public DisplayPacket(BlockPos pos,int doc,int mode,int category,int seconds,int brightness,long mask,boolean rear,boolean fill){this(pos,doc,mode,category,seconds,brightness,mask,rear,fill,Crop.NONE);}
 public static final Type<DisplayPacket> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(DatabaseMod.ID,"configure_display"));
 public static final StreamCodec<RegistryFriendlyByteBuf,DisplayPacket> CODEC=new StreamCodec<>(){
 public DisplayPacket decode(RegistryFriendlyByteBuf b){return new DisplayPacket(b.readBlockPos(),b.readVarInt(),b.readVarInt(),b.readVarInt(),b.readVarInt(),b.readVarInt(),b.readLong(),b.readBoolean(),b.readBoolean(),new Crop(b.readFloat(),b.readFloat(),b.readFloat(),b.readFloat(),b.readFloat(),b.readFloat(),b.readFloat(),b.readBoolean(),b.readFloat(),b.readFloat()));}
 public void encode(RegistryFriendlyByteBuf b,DisplayPacket p){b.writeBlockPos(p.pos());b.writeVarInt(p.doc());b.writeVarInt(p.mode());b.writeVarInt(p.category());b.writeVarInt(p.seconds());b.writeVarInt(p.brightness());b.writeLong(p.mask());b.writeBoolean(p.rear());b.writeBoolean(p.fill());b.writeFloat(p.crop().x());b.writeFloat(p.crop().y());b.writeFloat(p.crop().zoom());b.writeFloat(p.crop().areaW());b.writeFloat(p.crop().areaH());b.writeFloat(p.crop().outX());b.writeFloat(p.crop().outY());b.writeBoolean(p.crop().stretch());b.writeFloat(p.crop().sourceW());b.writeFloat(p.crop().sourceH());}
 };
 @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
 public static void register(RegisterPayloadHandlersEvent e){var r=e.registrar("13");r.playToServer(OrientationPacket.TYPE,OrientationPacket.CODEC,OrientationPacket::handle);r.playToServer(TerminalPacket.TYPE,TerminalPacket.CODEC,TerminalPacket::handle);r.playToServer(DisplayLockPacket.TYPE,DisplayLockPacket.CODEC,DisplayLockPacket::handle);r.playToServer(TYPE,CODEC,DisplayPacket::handle);r.playToServer(PersonalPacket.Import.TYPE,PersonalPacket.Import.CODEC,PersonalImages::request);r.playToClient(PersonalPacket.Chunk.TYPE,PersonalPacket.Chunk.CODEC,(p,c)->c.enqueueWork(()->PersonalClient.accept(p)));}
 private static void handle(DisplayPacket p,IPayloadContext c){c.enqueueWork(()->{
 if(!(c.player() instanceof ServerPlayer player)||player.isSpectator()||!Catalog.validId(p.doc()))return;
 ServerLevel l=player.serverLevel();BlockPos pos=p.pos();
 if(!l.hasChunkAt(pos)||player.distanceToSqr(pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5)>36||!l.mayInteract(player,pos)||!player.mayBuild()){player.sendSystemMessage(net.minecraft.network.chat.Component.literal("PokéLab : écran trop éloigné ou modification non autorisée."));return;}
 BlockState s=l.getBlockState(pos);
 if(!(s.getBlock() instanceof DisplayBlock display)){player.sendSystemMessage(net.minecraft.network.chat.Component.literal("PokéLab : écran introuvable."));return;}
 var base=DisplayBlock.anchor(pos,s);if(l.getBlockEntity(base) instanceof DisplayConfig cfg&&cfg.locked(p.rear())){player.sendSystemMessage(net.minecraft.network.chat.Component.literal("PokéLab : face verrouillée. Ouvrir le cadenas avant de modifier."));return;}
 if(!p.crop().valid()||p.mode()<0||p.mode()>3||p.brightness()<0||p.brightness()>2||!DisplayConfig.validCategory(p.category())||!DisplayConfig.validDuration(p.seconds())||!DisplayConfig.validMask(p.mask())||DisplayConfig.documents(p.category(),p.mask()).stream().noneMatch(d->d.id()==p.doc())){player.sendSystemMessage(net.minecraft.network.chat.Component.literal("PokéLab : réglages invalides."));return;}
 String issue=display.checkAndRepair(l,pos,s,player);
 if(issue!=null){player.sendSystemMessage(net.minecraft.network.chat.Component.literal("PokéLab : "+issue+"."));return;}
 boolean ok=display.configure(l,pos,s,p.doc(),p.mode(),p.category(),p.seconds(),p.brightness(),p.mask(),p.rear(),p.fill(),p.crop());
 player.sendSystemMessage(net.minecraft.network.chat.Component.literal(ok?"PokéLab : face "+(p.rear()?"arrière":"avant")+" mise à jour.":"PokéLab : sélection refusée (écran incomplet ou réglages invalides)."));
 });}
}
