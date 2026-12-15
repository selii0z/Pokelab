package fr.pokelab.docs;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
/** Per-face, bounded semantic screen state. No screenshots or private URL fields. */
public final class TerminalState{
 int page=0,filter=0,offset=0,preview=1,doc=1,mode=0,dept=0,seconds=30,brightness=2;
 String query="";
 long mask=DisplayConfig.ALL_MASK,favorites=0;
 boolean fill=false;
 Crop crop=Crop.NONE;
 int cropDoc=1;
 public TerminalState copy(){var t=new TerminalState();t.page=page;t.filter=filter;t.offset=offset;t.preview=preview;t.doc=doc;t.mode=mode;t.dept=dept;t.seconds=seconds;t.brightness=brightness;t.query=query;t.mask=mask;t.favorites=favorites;t.fill=fill;t.crop=crop;t.cropDoc=cropDoc;return t;}
 boolean valid(){return page>=0&&page<=4&&filter>=0&&filter<Catalog.CATEGORIES.size()&&offset>=0&&offset<=38&&query!=null&&query.length()<=80&&query.codePoints().noneMatch(Character::isISOControl)&&Catalog.validId(preview)&&Catalog.validId(doc)&&mode>=0&&mode<=3&&DisplayConfig.validCategory(dept)&&DisplayConfig.validDuration(seconds)&&brightness>=0&&brightness<=2&&(mask&~DisplayConfig.VALID_MASK)==0&&(favorites&~DisplayConfig.VALID_MASK)==0&&crop!=null&&crop.valid()&&Catalog.validId(cropDoc);}
 CompoundTag save(){var t=new CompoundTag();t.putInt("Page",page);t.putInt("Filter",filter);t.putInt("Offset",offset);t.putString("Query",query);t.putInt("Preview",preview);t.putInt("Doc",doc);t.putInt("Mode",mode);t.putInt("Dept",dept);t.putInt("Seconds",seconds);t.putInt("Brightness",brightness);t.putLong("Mask",mask);t.putLong("Favorites",favorites);t.putBoolean("Fill",fill);t.putInt("CropDoc",cropDoc);t.putFloat("X",crop.x());t.putFloat("Y",crop.y());t.putFloat("Zoom",crop.zoom());t.putFloat("W",crop.areaW());t.putFloat("H",crop.areaH());return t;}
 static TerminalState load(CompoundTag n){if(!n.contains("Page"))return new TerminalState();var t=new TerminalState();t.page=n.getInt("Page");t.filter=n.getInt("Filter");t.offset=n.getInt("Offset");t.query=n.getString("Query");t.preview=n.getInt("Preview");t.doc=n.getInt("Doc");t.mode=n.getInt("Mode");t.dept=n.getInt("Dept");t.seconds=n.getInt("Seconds");t.brightness=n.getInt("Brightness");t.mask=n.getLong("Mask");t.favorites=n.getLong("Favorites");t.fill=n.getBoolean("Fill");t.cropDoc=n.getInt("CropDoc");t.crop=new Crop(n.getFloat("X"),n.getFloat("Y"),n.getFloat("Zoom"),n.getFloat("W"),n.getFloat("H"));return t.valid()?t:new TerminalState();}
 void encode(RegistryFriendlyByteBuf b){b.writeVarInt(page);b.writeVarInt(filter);b.writeVarInt(offset);b.writeUtf(query,80);b.writeVarInt(preview);b.writeVarInt(doc);b.writeVarInt(mode);b.writeVarInt(dept);b.writeVarInt(seconds);b.writeVarInt(brightness);b.writeLong(mask);b.writeLong(favorites);b.writeBoolean(fill);b.writeVarInt(cropDoc);b.writeFloat(crop.x());b.writeFloat(crop.y());b.writeFloat(crop.zoom());b.writeFloat(crop.areaW());b.writeFloat(crop.areaH());}
 static TerminalState decode(RegistryFriendlyByteBuf b){var t=new TerminalState();t.page=b.readVarInt();t.filter=b.readVarInt();t.offset=b.readVarInt();t.query=b.readUtf(80);t.preview=b.readVarInt();t.doc=b.readVarInt();t.mode=b.readVarInt();t.dept=b.readVarInt();t.seconds=b.readVarInt();t.brightness=b.readVarInt();t.mask=b.readLong();t.favorites=b.readLong();t.fill=b.readBoolean();t.cropDoc=b.readVarInt();t.crop=new Crop(b.readFloat(),b.readFloat(),b.readFloat(),b.readFloat(),b.readFloat());return t;}
}
