package io.github.selii0z.pokelab.embryo;
import io.github.selii0z.pokelab.LabContent;
import io.github.selii0z.pokelab.incubation.EggTimer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;

public final class AnalyzerMenu extends AbstractContainerMenu {
    private final Container machine;
    private final AnalyzerEntity analyzer;
    private final Player viewer;
    private final ContainerData data;
    private int selection=-1;
    public AnalyzerMenu(int id,Inventory inventory){this(id,inventory,new SimpleContainer(AnalysisRules.SLOTS),null);}
    public AnalyzerMenu(int id,Inventory inventory,AnalyzerEntity analyzer){this(id,inventory,analyzer,analyzer);}
    private AnalyzerMenu(int id,Inventory inventory,Container machine,AnalyzerEntity analyzer){
        super(LabContent.ANALYZER_MENU.get(),id);this.machine=machine;this.analyzer=analyzer;this.viewer=inventory.player;
        checkContainerSize(machine,AnalysisRules.SLOTS);
        data=new SimpleContainerData(AnalysisRules.DATA_SIZE);addDataSlots(data);
        for(int i=0;i<AnalysisRules.SLOTS;i++)addSlot(new Slot(machine,i,8+(i%6)*18,28+(i/6)*18){
            @Override public boolean mayPlace(ItemStack stack){return EggTimer.accepts(stack);}
            @Override public int getMaxStackSize(){return 1;}
        });
        for(int r=0;r<3;r++)for(int c=0;c<9;c++)addSlot(new Slot(inventory,9+r*9+c,8+c*18,133+r*18));
        for(int c=0;c<9;c++)addSlot(new Slot(inventory,c,8+c*18,191));
    }
    public int energy(){return data.get(0);}
    public int progress(){return data.get(1);}
    public int status(){return data.get(2);}
    public int selected(){return data.get(3)-1;}
    public int reportStatus(){return data.get(4);}
    public boolean analyzed(int i){int mask=(data.get(11)&65535)|((data.get(12)&65535)<<16);return AnalysisRules.validSlot(i)&&(mask&(1<<i))!=0;}
    public int iv(int i){return data.get(5+i);}
    public String text(int field){
        StringBuilder s=new StringBuilder();for(int i=0;i<AnalysisRules.TEXT_LENGTH;i++){
            int c=data.get(AnalysisRules.BASE+field*AnalysisRules.TEXT_LENGTH+i)&65535;if(c==0)break;s.append((char)c);
        }return s.toString();
    }
    @Override public void broadcastChanges(){
        if(analyzer!=null){
            boolean allowed=viewer instanceof ServerPlayer server&&AnalyzerBlock.allowed(server)&&stillValid(viewer);
            EggReport report=allowed?analyzer.report(selection):null;
            data.set(0,analyzer.energy().getEnergyStored());data.set(1,analyzer.progress());data.set(2,analyzer.status());
            data.set(3,selection+1);data.set(4,!allowed?3:report==null?0:report.available()?1:2);
            for(int i=0;i<6;i++)data.set(5+i,report==null?-1:report.ivs()[i]);
            int mask=0;if(allowed)for(int i=0;i<AnalysisRules.SLOTS;i++)if(analyzer.report(i)!=null)mask|=1<<i;
            data.set(11,mask&65535);data.set(12,(mask>>>16)&65535);
            for(int field=0;field<AnalysisRules.FIELDS;field++)for(int i=0;i<AnalysisRules.TEXT_LENGTH;i++)
                data.set(AnalysisRules.BASE+field*AnalysisRules.TEXT_LENGTH+i,report==null?0:report.character(field,i));
        }
        super.broadcastChanges();
    }
    @Override public boolean clickMenuButton(Player player,int id){
        if(analyzer==null||player!=viewer||!(player instanceof ServerPlayer server)||!stillValid(player)||!AnalyzerBlock.allowed(server))return false;
        if(id==0)return analyzer.start();
        int slot=id-1;if(!AnalysisRules.validSlot(slot)||machine.getItem(slot).isEmpty())return false;
        selection=slot;return true;
    }
    @Override public boolean stillValid(Player p){return machine.stillValid(p);}
    @Override public ItemStack quickMoveStack(Player player,int index){
        if(index<0||index>=slots.size())return ItemStack.EMPTY;
        Slot slot=slots.get(index);if(!slot.hasItem()||!slot.mayPickup(player))return ItemStack.EMPTY;
        ItemStack stack=slot.getItem(),original=stack.copy();int n=AnalysisRules.SLOTS;
        if(index<n){if(!moveItemStackTo(stack,n,n+36,true))return ItemStack.EMPTY;}
        else if(!EggTimer.accepts(stack)||!moveItemStackTo(stack,0,n,false))return ItemStack.EMPTY;
        if(stack.getCount()==original.getCount())return ItemStack.EMPTY;
        if(stack.isEmpty())slot.set(ItemStack.EMPTY);else slot.setChanged();
        slot.onTake(player,stack);return original;
    }
}
