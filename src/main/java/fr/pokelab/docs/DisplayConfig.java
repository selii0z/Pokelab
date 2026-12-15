package fr.pokelab.docs;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class DisplayConfig extends BlockEntity {
 public static final int[] DURATIONS={10,15,30,60,120,300};
 public static final int PERSONAL=9,CUSTOM=10;
 public static final long ALL_MASK=(1L<<29)-1, VALID_MASK=((1L<<38)-1)&~(1L<<29);
 public static long availableMask(){long m=0;for(var d:Catalog.docs())m|=1L<<(d.id()-1);return m;}
 private int mode=0,category=0,seconds=30,selected=1;
 private long mask=ALL_MASK;
 private long due=0;
 private boolean frontFill=false;
 private int tilt=0,swivel=0;
 public int tilt(){return tilt;} public int swivel(){return swivel;}
 public void orientation(int tilt,int swivel){this.tilt=MiniGeometry.angle(tilt);this.swivel=MiniGeometry.angle(swivel);setChanged();}
 private boolean frontLocked=true,rearLocked=true;
 private TerminalState frontTerminal=new TerminalState(),rearTerminal=new TerminalState();
 public TerminalState terminal(boolean rear){return rear?rearTerminal:frontTerminal;}
 public void terminal(boolean rear,TerminalState state){if(rear)rearTerminal=state.copy();else frontTerminal=state.copy();setChanged();}
 public boolean locked(boolean rear){return rear?rearLocked:frontLocked;}
 public void locked(boolean rear,boolean value){if(rear)rearLocked=value;else frontLocked=value;setChanged();}
 private Crop frontCrop=Crop.NONE,rearCrop=Crop.NONE;
 public Crop crop(boolean rear){return rear?rearCrop:frontCrop;}
 public void crop(boolean rear,Crop crop){if(rear)rearCrop=crop;else frontCrop=crop;setChanged();}
 private static CompoundTag writeCrop(Crop c){CompoundTag t=new CompoundTag();t.putFloat("X",c.x());t.putFloat("Y",c.y());t.putFloat("Zoom",c.zoom());t.putFloat("Width",c.areaW());t.putFloat("Height",c.areaH());t.putFloat("OutX",c.outX());t.putFloat("OutY",c.outY());t.putBoolean("Stretch",c.stretch());t.putFloat("SourceW",c.sourceW());t.putFloat("SourceH",c.sourceH());return t;}
 private static Crop readCrop(CompoundTag t){Crop c=new Crop(t.getFloat("X"),t.getFloat("Y"),t.getFloat("Zoom"),t.contains("Width")?t.getFloat("Width"):1f,t.contains("Height")?t.getFloat("Height"):1f,t.contains("OutX")?t.getFloat("OutX"):.5f,t.contains("OutY")?t.getFloat("OutY"):.5f,t.getBoolean("Stretch"),t.getFloat("SourceW"),t.getFloat("SourceH"));return c.valid()&&c.enabled()?c:Crop.NONE;}
 private Face rear=new Face(1,0,0,30,2,ALL_MASK,false,0);
 public record Face(int doc,int mode,int category,int seconds,int brightness,long mask,boolean fill,long due){
  public int visibleDoc(){return mode==3?30:doc;}
 }
 public Face rear(){return rear;}
 public boolean frontFill(){return frontFill;}
 public void frontFill(boolean value){frontFill=value;setChanged();}
 public void rear(Face value){rear=value;setChanged();}
 private static int clamp(int x,int a,int b){return Math.max(a,Math.min(b,x));}
 private static CompoundTag writeFace(Face f){CompoundTag t=new CompoundTag();t.putInt("Doc",f.doc());t.putInt("Mode",f.mode());t.putInt("Category",f.category());t.putInt("Seconds",f.seconds());t.putInt("Brightness",f.brightness());t.putLong("Playlist64",f.mask());t.putBoolean("Fill",f.fill());t.putLong("Due",f.due());return t;}
 private static Face readFace(CompoundTag t){int c=t.getInt("Category"),s=t.getInt("Seconds");boolean modern=t.contains("Playlist64");if(!modern&&c==9)c=CUSTOM;long m=modern?t.getLong("Playlist64"):t.getInt("Playlist");return new Face(Catalog.validId(t.getInt("Doc"))?t.getInt("Doc"):1,clamp(t.getInt("Mode"),0,3),validCategory(c)?c:0,validDuration(s)?s:30,clamp(t.getInt("Brightness"),0,2),validMask(m)?m:ALL_MASK,t.getBoolean("Fill"),Math.max(0,t.getLong("Due")));}
 public DisplayConfig(BlockPos pos,BlockState state){super(DatabaseMod.DISPLAY_CONFIG.get(),pos,state);}
 public int mode(){return mode;} public int category(){return category;} public int seconds(){return seconds;} public long due(){return due;}
 public static boolean validDuration(int s){for(int n:DURATIONS)if(n==s)return true;return false;}
 public static boolean validCategory(int c){return c>=0&&c<=CUSTOM;}
 public long mask(){return mask;}
 public static boolean validMask(long mask){return mask>0&&(mask&~VALID_MASK)==0;}
 public static String categoryName(int cat){return cat==CUSTOM?"Playlist personnalisée":Catalog.CATEGORIES.get(cat);}
 public static java.util.List<Catalog.Doc> documents(int cat,long mask){return Catalog.docs().stream().filter(d->cat==CUSTOM?(mask&(1L<<(d.id()-1)))!=0:cat==0||d.category().equals(Catalog.CATEGORIES.get(cat))).toList();}
 public static java.util.List<Catalog.Doc> documents(int cat){return documents(cat,availableMask());}
 public static int next(int doc,int category,long mask,int direction){var list=documents(category,mask);if(list.isEmpty())return doc;int index=-1;for(int i=0;i<list.size();i++)if(list.get(i).id()==doc){index=i;break;}if(index<0)return list.getFirst().id();return list.get(Math.floorMod(index+direction,list.size())).id();}
 public void settings(int mode,int category,int seconds,long mask,long due){this.mask=mask;this.mode=mode;this.category=category;this.seconds=seconds;this.due=due;setChanged();}
 public int selected(){return selected;} public void selected(int value){selected=Catalog.validId(value)?value:1;setChanged();}
 public void due(long value){due=value;setChanged();}
 @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider registries){super.saveAdditional(tag,registries);tag.put("FrontTerminal",frontTerminal.save());tag.put("RearTerminal",rearTerminal.save());tag.putBoolean("FrontLocked",frontLocked);tag.putBoolean("RearLocked",rearLocked);tag.put("FrontCrop",writeCrop(frontCrop));tag.put("RearCrop",writeCrop(rearCrop));tag.putInt("MiniTilt",tilt);tag.putInt("MiniSwivel",swivel);tag.putBoolean("FrontFill",frontFill);tag.put("RearFace",writeFace(rear));tag.putLong("Playlist64",mask);tag.putInt("Selected",selected);tag.putInt("Mode",mode);tag.putInt("Category",category);tag.putInt("Seconds",seconds);tag.putLong("Due",due);}
 @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider registries){super.loadAdditional(tag,registries);frontTerminal=TerminalState.load(tag.getCompound("FrontTerminal"));rearTerminal=TerminalState.load(tag.getCompound("RearTerminal"));frontLocked=!tag.contains("FrontLocked")||tag.getBoolean("FrontLocked");rearLocked=!tag.contains("RearLocked")||tag.getBoolean("RearLocked");frontCrop=readCrop(tag.getCompound("FrontCrop"));rearCrop=readCrop(tag.getCompound("RearCrop"));tilt=MiniGeometry.angle(tag.getInt("MiniTilt"));swivel=MiniGeometry.angle(tag.getInt("MiniSwivel"));frontFill=tag.getBoolean("FrontFill");rear=tag.contains("RearFace")?readFace(tag.getCompound("RearFace")):new Face(Math.max(1,Math.min(29,getBlockState().getValue(DisplayBlock.DOC))),0,0,30,2,ALL_MASK,false,0);boolean modern=tag.contains("Playlist64");long m=modern?tag.getLong("Playlist64"):tag.getInt("Playlist");mask=validMask(m)?m:ALL_MASK;selected=Catalog.validId(tag.getInt("Selected"))?tag.getInt("Selected"):1;mode=Math.max(0,Math.min(3,tag.getInt("Mode")));int c=tag.getInt("Category");if(!modern&&c==9)c=CUSTOM;category=validCategory(c)?c:0;int s=tag.getInt("Seconds");seconds=validDuration(s)?s:30;due=Math.max(0,tag.getLong("Due"));}
 @Override public CompoundTag getUpdateTag(HolderLookup.Provider registries){return saveWithoutMetadata(registries);}
 @Override public ClientboundBlockEntityDataPacket getUpdatePacket(){return ClientboundBlockEntityDataPacket.create(this);}
}
