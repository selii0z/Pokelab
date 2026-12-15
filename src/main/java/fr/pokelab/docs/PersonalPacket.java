package fr.pokelab.docs;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
public final class PersonalPacket{
 public static final int MAX_BYTES=4*1024*1024,CHUNK=128*1024,MAX_SIDE=4096,MAX_PIXELS=12000000;
 public record Import(String title,String url) implements CustomPacketPayload{
 public static final Type<Import> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(DatabaseMod.ID,"import_image"));
 public static final StreamCodec<RegistryFriendlyByteBuf,Import> CODEC=new StreamCodec<>(){
 public Import decode(RegistryFriendlyByteBuf b){return new Import(b.readUtf(60),b.readUtf(1024));}
 public void encode(RegistryFriendlyByteBuf b,Import p){b.writeUtf(p.title(),60);b.writeUtf(p.url(),1024);}
 };public Type<? extends CustomPacketPayload> type(){return TYPE;}
 }
 public record Chunk(int id,String title,int width,int height,int total,int offset,byte[] data) implements CustomPacketPayload{
 public static final Type<Chunk> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(DatabaseMod.ID,"personal_image"));
 public static final StreamCodec<RegistryFriendlyByteBuf,Chunk> CODEC=new StreamCodec<>(){
 public Chunk decode(RegistryFriendlyByteBuf b){return new Chunk(b.readVarInt(),b.readUtf(60),b.readVarInt(),b.readVarInt(),b.readVarInt(),b.readVarInt(),b.readByteArray(CHUNK));}
 public void encode(RegistryFriendlyByteBuf b,Chunk p){b.writeVarInt(p.id());b.writeUtf(p.title(),60);b.writeVarInt(p.width());b.writeVarInt(p.height());b.writeVarInt(p.total());b.writeVarInt(p.offset());b.writeByteArray(p.data());}
 };public Type<? extends CustomPacketPayload> type(){return TYPE;}
 }
 public static boolean sizeOK(int w,int h){return w>0&&h>0&&w<=MAX_SIDE&&h<=MAX_SIDE&&(long)w*h<=MAX_PIXELS;}
}
