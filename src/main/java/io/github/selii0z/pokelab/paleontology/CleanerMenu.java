package io.github.selii0z.pokelab.paleontology;
import io.github.selii0z.pokelab.LabContent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
public final class CleanerMenu extends AbstractContainerMenu {
    private final ContainerData data=new SimpleContainerData(10);
    private final Container inventory;
    private final CleanerEntity machine;
    private final Player viewer;
    public CleanerMenu(int id,Inventory inv){this(id,inv,null);}
    public CleanerMenu(int id,Inventory inv,CleanerEntity machine){
        super(LabContent.CLEANER_MENU.get(),id);this.machine=machine;viewer=inv.player;inventory=machine==null?new SimpleContainer(2):machine;addDataSlots(data);
        addSlot(new Slot(inventory,0,28,53){@Override public boolean mayPlace(ItemStack s){return CleanerEntity.accepts(s);}});
        addSlot(new Slot(inventory,1,153,53){@Override public boolean mayPlace(ItemStack s){return false;}});
        for(int r=0;r<3;r++)for(int c=0;c<9;c++)addSlot(new Slot(inv,c+r*9+9,12+c*18,167+r*18));
        for(int c=0;c<9;c++)addSlot(new Slot(inv,c,12+c*18,225));
    }
    @Override public void broadcastChanges(){
        if(!viewer.level().isClientSide&&!stillValid(viewer))return;
        if(machine!=null&&viewer instanceof ServerPlayer p){
            data.set(0,machine.energy().getEnergyStored());data.set(1,machine.progress());data.set(2,machine.status());data.set(3,CleanerBlock.allowed(p)?1:0);data.set(4,machine.automatic()?1:0);data.set(5,canConfigure(p)?1:0);data.set(6,machine.faceMask());data.set(7,machine.redstoneMode());data.set(8,machine.signalPermits()?1:0);data.set(9,machine.recipeFilter());
        }
        super.broadcastChanges();
    }
    private boolean canConfigure(ServerPlayer p){
        return machine!=null&&machine.security().configures(p)&&CleanerBlock.allowed(p)&&io.github.selii0z.pokelab.research.ResearchData.get(p.serverLevel().getServer()).read(p.getUUID()).unlocked().contains(io.github.selii0z.pokelab.research.Technology.ENGINEERING);
    }
    @Override public boolean clickMenuButton(Player p,int id){
        if(machine==null||viewer!=p||!(p instanceof ServerPlayer server)||p.isSpectator()||!stillValid(p)||!CleanerBlock.allowed(server))return false;
        if(id==0)return !machine.automatic()&&machine.start();
        if(id==1&&canConfigure(server)){machine.toggleAutomatic();machine.security().record(server,io.github.selii0z.pokelab.security.MachineAudit.Kind.AUTO,machine.automatic()?"1":"0");machine.setChanged();return true;}
        if(id>=10&&id<16&&canConfigure(server)){machine.cycleFace(id-10);machine.security().record(server,io.github.selii0z.pokelab.security.MachineAudit.Kind.FACE,(id-10)+":"+io.github.selii0z.pokelab.automation.AutomationConfig.role(machine.faceMask(),id-10));machine.setChanged();return true;}
        if(id==16&&canConfigure(server)){machine.cycleRedstone();machine.security().record(server,io.github.selii0z.pokelab.security.MachineAudit.Kind.REDSTONE,Integer.toString(machine.redstoneMode()));machine.setChanged();return true;}
        if(id==17&&canConfigure(server)){machine.cycleRecipeFilter();machine.security().record(server,io.github.selii0z.pokelab.security.MachineAudit.Kind.RECIPE,Integer.toString(machine.recipeFilter()));machine.setChanged();return true;}
        return false;
    }
    public int recipeFilter(){return data.get(9);}
    public int faceRole(int i){return io.github.selii0z.pokelab.automation.AutomationConfig.role(data.get(6),i);}
    public int redstoneMode(){return data.get(7);}
    public boolean signalPermits(){return data.get(8)!=0;}
    public boolean automatic(){return data.get(4)!=0;}
    public boolean canConfigure(){return data.get(5)!=0;}
    public int energy(){return Math.max(0,Math.min(CleaningRules.CAPACITY,data.get(0)));}
    public int progress(){return Math.max(0,Math.min(CleaningRules.TICKS,data.get(1)));}
    public int status(){return data.get(2);}
    public boolean allowed(){return data.get(3)!=0;}
    public boolean ready(){return CleanerEntity.accepts(slots.get(0).getItem())&&!slots.get(1).hasItem();}
    @Override public boolean stillValid(Player p){return inventory.stillValid(p);}
    @Override public void clicked(int slot,int button,net.minecraft.world.inventory.ClickType type,Player p){
        if(!p.level().isClientSide&&(!stillValid(p)||p.isSpectator()))return;
        super.clicked(slot,button,type,p);
    }
    @Override public ItemStack quickMoveStack(Player p,int index){
        if(!p.level().isClientSide&&(!stillValid(p)||p.isSpectator()))return ItemStack.EMPTY;
        if(index<0||index>=slots.size())return ItemStack.EMPTY;Slot slot=slots.get(index);if(!slot.hasItem()||!slot.mayPickup(p))return ItemStack.EMPTY;
        ItemStack stack=slot.getItem(),copy=stack.copy();
        if(index<2){if(!moveItemStackTo(stack,2,slots.size(),true))return ItemStack.EMPTY;}
        else if(!CleanerEntity.accepts(stack)||!moveItemStackTo(stack,0,1,false))return ItemStack.EMPTY;
        if(stack.getCount()==copy.getCount())return ItemStack.EMPTY;
        if(stack.isEmpty())slot.set(ItemStack.EMPTY);else slot.setChanged();
        slot.onTake(p,stack);return copy;
    }
}
