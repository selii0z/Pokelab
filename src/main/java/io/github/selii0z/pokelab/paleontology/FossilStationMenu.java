package io.github.selii0z.pokelab.paleontology;
import io.github.selii0z.pokelab.LabContent;
import io.github.selii0z.pokelab.research.ResearchData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;

public final class FossilStationMenu extends AbstractContainerMenu {
    private static final int BASE=6,FIELDS=BASE+2*FossilRules.TEXT;
    private final ContainerData data=new SimpleContainerData(FIELDS);
    private final Container inventory;
    private final FossilStationEntity station;
    private final Player viewer;
    public FossilStationMenu(int id,Inventory inv){this(id,inv,null);}
    public FossilStationMenu(int id,Inventory inv,FossilStationEntity station){
        super(LabContent.FOSSIL_STATION_MENU.get(),id);this.station=station;this.viewer=inv.player;inventory=station==null?new SimpleContainer(2):station;addDataSlots(data);
        for(int i=0;i<2;i++)addSlot(new Slot(inventory,i,24+42*i,52){@Override public boolean mayPlace(ItemStack stack){return FossilReport.accepts(stack);}@Override public int getMaxStackSize(){return 1;}});
        for(int r=0;r<3;r++)for(int c=0;c<9;c++)addSlot(new Slot(inv,c+r*9+9,12+c*18,167+r*18));
        for(int c=0;c<9;c++)addSlot(new Slot(inv,c,12+c*18,225));
    }
    private void text(int field,String value){for(int i=0;i<FossilRules.TEXT;i++)data.set(BASE+field*FossilRules.TEXT+i,i<value.length()?value.charAt(i):0);}
    @Override public void broadcastChanges(){
        if(station!=null&&!stillValid(viewer))return;
        if(station!=null&&viewer instanceof ServerPlayer p){
            boolean allowed=stillValid(p)&&FossilStationBlock.allowed(p);var report=allowed?station.report():null;
            data.set(0,station.energy().getEnergyStored());data.set(1,station.progress());data.set(2,station.status());data.set(3,allowed?1:0);data.set(4,report==null?0:report.status());
            data.set(5,report!=null&&ResearchData.get(p.serverLevel().getServer()).hasFossil(p.getUUID(),report.id())?1:0);
            text(0,report==null?"":report.species());text(1,report==null?"":report.form());
        }
        super.broadcastChanges();
    }
    @Override public boolean clickMenuButton(Player p,int id){
        if(station==null||p!=viewer||!(p instanceof ServerPlayer server)||p.isSpectator()||!stillValid(p)||!FossilStationBlock.allowed(server))return false;
        return id==0?station.start():id==1&&station.register(server);
    }
    public int energy(){return data.get(0);}
    public int progress(){return data.get(1);}
    public int status(){return data.get(2);}
    public boolean allowed(){return data.get(3)!=0;}
    public int result(){return data.get(4);}
    public boolean registered(){return data.get(5)!=0;}
    public String text(int field){StringBuilder s=new StringBuilder();for(int i=0;i<FossilRules.TEXT;i++){int c=data.get(BASE+field*FossilRules.TEXT+i)&65535;if(c==0)break;s.append((char)c);}return s.toString();}
    @Override public boolean stillValid(Player p){return station==null||station.getLevel()!=null&&io.github.selii0z.pokelab.security.PhysicalSession.valid(viewer,p,ContainerLevelAccess.create(station.getLevel(),station.getBlockPos()),LabContent.FOSSIL_STATION.get(),station);}
    @Override public void clicked(int slot,int button,ClickType type,Player p){
        if(!p.level().isClientSide&&!stillValid(p))return;
        super.clicked(slot,button,type,p);
    }
    @Override public ItemStack quickMoveStack(Player p,int index){
        if(!p.level().isClientSide&&!stillValid(p))return ItemStack.EMPTY;
        if(index<0||index>=slots.size())return ItemStack.EMPTY;Slot slot=slots.get(index);if(!slot.hasItem())return ItemStack.EMPTY;
        ItemStack stack=slot.getItem(),copy=stack.copy();
        if(index<2){if(!moveItemStackTo(stack,2,slots.size(),true))return ItemStack.EMPTY;}
        else if(!FossilReport.accepts(stack)||!moveItemStackTo(stack,0,2,false))return ItemStack.EMPTY;
        if(stack.isEmpty())slot.set(ItemStack.EMPTY);else slot.setChanged();
        if(stack.getCount()==copy.getCount())return ItemStack.EMPTY;slot.onTake(p,stack);return copy;
    }
}
