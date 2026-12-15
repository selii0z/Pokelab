package fr.pokelab.docs;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class DisplayConfig extends BlockEntity {
 public static final int[] DURATIONS={10,15,30,60,120,300};
 public static final int PERSONAL=9, CUSTOM=10;
 public static final long ORIGINAL_MASK=(1L<<29)-1, ALL_MASK=((1L<<38)-1)&~(1L<<29);
 private int mode=0,category=0,seconds=30,selected=1;
 private long mask=ORIGINAL_MASK;
 private long due=0;
 public DisplayConfig(BlockPos pos,BlockState state){super(DatabaseMod.DISPLAY_CONFIG.get(),pos,state);}
 public int mode(){return mode;} public int category(){return category;} public int seconds(){return seconds;} public long due(){return due;}
 public static boolean validDuration(int s){for(int n:DURATIONS)if(n==s)return true;return false;}
 public static boolean validCategory(int c){return c>=0&&c<=CUSTOM;}
 public long mask(){return mask;}
 public static boolean validMask(long mask){return mask>0&&(mask&~ALL_MASK)==0;}
 public static String categoryName(int cat){return cat==CUSTOM?"Playlist personnalisée":Catalog.CATEGORIES.get(cat);}
 public static java.util.List<Catalog.Doc> documents(int cat,long mask){return Catalog.DOCS.stream().filter(d->cat==CUSTOM?(mask&(1L<<(d.id()-1)))!=0:(cat==0?d.id()<=29:d.category().equals(Catalog.CATEGORIES.get(cat)))).toList();}
 public static java.util.List<Catalog.Doc> documents(int cat){return documents(cat,ALL_MASK);}
 public static int next(int doc,int category,long mask,int direction){var list=documents(category,mask);if(list.isEmpty())return doc;int index=-1;for(int i=0;i<list.size();i++)if(list.get(i).id()==doc){index=i;break;}if(index<0)return list.getFirst().id();return list.get(Math.floorMod(index+direction,list.size())).id();}
 public void settings(int mode,int category,int seconds,long mask,long due){this.mask=mask;this.mode=mode;this.category=category;this.seconds=seconds;this.due=due;setChanged();}
 public int selected(){return selected;} public void selected(int value){selected=Catalog.validId(value)?value:1;setChanged();}
 public void due(long value){due=value;setChanged();}
 @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider registries){super.saveAdditional(tag,registries);tag.putLong("PlaylistV2",mask);tag.putInt("Selected",selected);tag.putInt("Mode",mode);tag.putInt("Category",category);tag.putInt("Seconds",seconds);tag.putLong("Due",due);}
 @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider registries){super.loadAdditional(tag,registries);boolean migrated=tag.contains("PlaylistV2");long m=migrated?tag.getLong("PlaylistV2"):tag.getInt("Playlist");mask=validMask(m)?m:ORIGINAL_MASK;int id=tag.getInt("Selected");selected=Catalog.validId(id)?id:1;mode=Math.max(0,Math.min(3,tag.getInt("Mode")));int c=tag.getInt("Category");if(!migrated&&c==9)c=CUSTOM;category=validCategory(c)?c:0;int s=tag.getInt("Seconds");seconds=validDuration(s)?s:30;due=Math.max(0,tag.getLong("Due"));}
 @Override public CompoundTag getUpdateTag(HolderLookup.Provider registries){return saveWithoutMetadata(registries);}
 @Override public ClientboundBlockEntityDataPacket getUpdatePacket(){return ClientboundBlockEntityDataPacket.create(this);}
}
