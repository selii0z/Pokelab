package io.github.selii0z.pokelab.paleontology;
import io.github.selii0z.pokelab.LabContent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
public final class CleanerMenu extends AbstractContainerMenu {
    private final ContainerData data=new SimpleContainerData(4);
    private final Container inventory;
    private final CleanerEntity machine;
    private final Player viewer;
    public CleanerMenu(int id,Inventory inv){this(id,inv,null);}
    public CleanerMenu(int id,Inventory inv,CleanerEntity machine){
        super(LabContent.CLEANER_MENU.get(),id);this.machine=machine;viewer=inv.player;inventory=machine==null?new SimpleContainer(2):machine;addDataSlots(data);
        addSlot(new Slot(inventory,0,27,34){@Override public boolean mayPlace(ItemStack s){return CleanerEntity.accepts(s);}});
        addSlot(new Slot(inventory,1,133,34){@Override public boolean mayPlace(ItemStack s){return false;}});
        for(int r=0;r<3;r++)for(int c=0;c<9;c++)addSlot(new Slot(inv,c+r*9+9,8+c*18,124+r*18));
        for(int c=0;c<9;c++)addSlot(new Slot(inv,c,8+c*18,182));
    }
    @Override public void broadcastChanges(){
        if(machine!=null&&viewer instanceof ServerPlayer p){
            data.set(0,machine.energy().getEnergyStored());data.set(1,machine.progress());data.set(2,machine.status());data.set(3,CleanerBlock.allowed(p)?1:0);
        }
        super.broadcastChanges();
    }
    @Override public boolean clickMenuButton(Player p,int id){return id==0&&machine!=null&&viewer==p&&p instanceof ServerPlayer server&&!p.isSpectator()&&stillValid(p)&&CleanerBlock.allowed(server)&&machine.start();}
    public int energy(){return Math.max(0,Math.min(CleaningRules.CAPACITY,data.get(0)));}
    public int progress(){return Math.max(0,Math.min(CleaningRules.TICKS,data.get(1)));}
    public int status(){return data.get(2);}
    public boolean allowed(){return data.get(3)!=0;}
    public boolean ready(){return CleanerEntity.accepts(slots.get(0).getItem())&&!slots.get(1).hasItem();}
    @Override public boolean stillValid(Player p){return inventory.stillValid(p);}
    @Override public ItemStack quickMoveStack(Player p,int index){
        if(index<0||index>=slots.size())return ItemStack.EMPTY;Slot slot=slots.get(index);if(!slot.hasItem()||!slot.mayPickup(p))return ItemStack.EMPTY;
        ItemStack stack=slot.getItem(),copy=stack.copy();
        if(index<2){if(!moveItemStackTo(stack,2,slots.size(),true))return ItemStack.EMPTY;}
        else if(!CleanerEntity.accepts(stack)||!moveItemStackTo(stack,0,1,false))return ItemStack.EMPTY;
        if(stack.getCount()==copy.getCount())return ItemStack.EMPTY;
        if(stack.isEmpty())slot.set(ItemStack.EMPTY);else slot.setChanged();
        slot.onTake(p,stack);return copy;
    }
}
