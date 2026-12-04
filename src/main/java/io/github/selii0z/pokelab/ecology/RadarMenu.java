package io.github.selii0z.pokelab.ecology;
import io.github.selii0z.pokelab.LabContent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public final class RadarMenu extends AbstractContainerMenu {
    public static final int BASE=8,STRIDE=10,FIELDS=BASE+STRIDE*SwarmRules.MAX_ACTIVE;
    private final ContainerData data;
    private final ContainerLevelAccess access;
    private final RadarTier tier;
    private final RadarEntity radar;
    private final Player viewer;
    public RadarMenu(int id,Inventory inventory){this(id,inventory,RadarTier.MK1);}
    public RadarMenu(int id,Inventory inventory,RadarTier tier){this(id,inventory,tier,new SimpleContainerData(FIELDS),ContainerLevelAccess.NULL,null);}
    private static MenuType<RadarMenu> type(RadarTier tier){return switch(tier){
        case MK1->LabContent.RADAR_MENU.get();case MK2->LabContent.RADAR_2_MENU.get();case MK3->LabContent.RADAR_3_MENU.get();
    };}
    private Block block(){return switch(tier){
        case MK1->LabContent.RADAR.get();case MK2->LabContent.RADAR_2.get();case MK3->LabContent.RADAR_3.get();
    };}
    public RadarMenu(int id,Inventory inventory,RadarTier tier,ContainerData data,ContainerLevelAccess access,RadarEntity radar){
        super(type(tier),id);checkContainerDataCount(data,FIELDS);this.data=data;this.access=access;this.tier=tier;this.radar=radar;viewer=inventory.player;addDataSlots(data);
    }
    public RadarTier tier(){return tier;}
    public int energy(){return Math.max(0,Math.min(tier.capacity,RadarTier.joinWords(data.get(0),data.get(1))));}
    public int status(){return data.get(2);}
    public int weather(){return data.get(3);}
    public boolean enabled(){return data.get(4)!=0;}
    public int count(){return Math.max(0,Math.min(SwarmRules.MAX_ACTIVE,data.get(5)));}
    public int networkNodes(){return Math.max(0,data.get(6));}
    public int networkAntennas(){return Math.max(0,data.get(7));}
    public int scale(){for(int i=0;i<count();i++)if(remote(i))return io.github.selii0z.pokelab.ecology.radio.RadioRules.MAX_RANGE;return tier.range;}
    private int value(int i,int field){return i>=0&&i<count()?data.get(BASE+i*STRIDE+field):0;}
    public int id(int i){return value(i,0);}
    public String species(int i){return RadarMath.species(value(i,1));}
    public int dx(int i){return value(i,2);}
    public int dz(int i){return value(i,3);}
    public int seconds(int i){return Math.max(0,value(i,4));}
    public int band(int i){return Math.max(0,value(i,5));}
    public SwarmRules.Kind kind(int i){return SwarmRules.Kind.fromCode(value(i,7));}
    public int direction(int i){return Math.clamp(value(i,8),0,8);}
    public int present(int i){return Math.clamp(value(i,9),-1,SwarmRules.BUDGET);}
    public boolean remote(int i){return value(i,6)!=0;}
    @Override public boolean stillValid(Player player){
        return radar==null||io.github.selii0z.pokelab.security.PhysicalSession.valid(viewer,player,access,block(),radar)&&RadarBlock.allowed((ServerPlayer)player,tier);
    }
    @Override public void broadcastChanges(){if(radar!=null&&!stillValid(viewer))return;super.broadcastChanges();}
    @Override public boolean clickMenuButton(Player player,int id){
        if(id!=0||radar==null||viewer!=player||!(player instanceof ServerPlayer)||!stillValid(player))return false;
        return access.evaluate((level,pos)->level.getBlockEntity(pos)==radar&&radar.toggle(),false);
    }
    @Override public ItemStack quickMoveStack(Player player,int index){return ItemStack.EMPTY;}
}
