package io.github.selii0z.pokelab.energy;
import io.github.selii0z.pokelab.LabContent;
import io.github.selii0z.pokelab.security.PhysicalSession;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;

public final class GeneratorMenu extends AbstractContainerMenu {
    private final GeneratorEntity machine;
    private final Player viewer;
    private final ContainerData data=new SimpleContainerData(6);
    private final ContainerLevelAccess access;
    public GeneratorMenu(int id,Inventory inv){this(id,inv,null);}
    public GeneratorMenu(int id,Inventory inv,GeneratorEntity machine){
        super(LabContent.GENERATOR_MENU.get(),id);this.machine=machine;viewer=inv.player;
        access=machine==null?ContainerLevelAccess.NULL:ContainerLevelAccess.create(machine.getLevel(),machine.getBlockPos());
        Container fuel=machine==null?new SimpleContainer(GeneratorRules.SLOTS):machine;
        addDataSlots(data);
        for(int i=0;i<GeneratorRules.SLOTS;i++)addSlot(new Slot(fuel,i,16+i*18,48){
            @Override public boolean mayPlace(ItemStack stack){return GeneratorEntity.accepts(stack);}
        });
        for(int row=0;row<3;row++)for(int col=0;col<9;col++)addSlot(new Slot(inv,9+row*9+col,16+col*18,135+row*18));
        for(int col=0;col<9;col++)addSlot(new Slot(inv,col,16+col*18,193));
        if(machine!=null)refresh();
    }
    private void refresh(){
        int energy=machine.energy().getEnergyStored(),remaining=machine.remaining();
        data.set(0,GeneratorRules.low(energy));data.set(1,GeneratorRules.high(energy));
        data.set(2,machine.burn());data.set(3,GeneratorRules.low(remaining));data.set(4,GeneratorRules.high(remaining));data.set(5,machine.enabled()?1:0);
    }
    public int energy(){return Math.clamp(GeneratorRules.join(data.get(0),data.get(1)),0,GeneratorRules.CAPACITY);}
    public int burn(){return Math.clamp(data.get(2),0,GeneratorRules.BURN_TICKS);}
    public int remaining(){return Math.clamp(GeneratorRules.join(data.get(3),data.get(4)),0,GeneratorRules.remaining(800,256));}
    public boolean enabled(){return data.get(5)!=0;}
    @Override public boolean stillValid(Player p){return machine==null||PhysicalSession.valid(viewer,p,access,LabContent.GENERATOR.get(),machine);}
    @Override public void broadcastChanges(){if(machine!=null){if(!stillValid(viewer))return;refresh();}super.broadcastChanges();}
    @Override public boolean clickMenuButton(Player p,int id){if(machine==null||id!=0||!stillValid(p))return false;machine.toggle();broadcastChanges();return true;}
    @Override public void clicked(int slot,int button,ClickType type,Player p){if(machine!=null&&!stillValid(p))return;super.clicked(slot,button,type,p);}
    @Override public ItemStack quickMoveStack(Player p,int index){
        if(!stillValid(p)||index<0||index>=slots.size())return ItemStack.EMPTY;
        Slot slot=slots.get(index);if(!slot.hasItem()||!slot.mayPickup(p))return ItemStack.EMPTY;
        ItemStack stack=slot.getItem(),original=stack.copy();
        if(index<GeneratorRules.SLOTS){if(!moveItemStackTo(stack,GeneratorRules.SLOTS,slots.size(),true))return ItemStack.EMPTY;}
        else if(!GeneratorEntity.accepts(stack)||!moveItemStackTo(stack,0,GeneratorRules.SLOTS,false))return ItemStack.EMPTY;
        if(stack.isEmpty())slot.set(ItemStack.EMPTY);else slot.setChanged();
        slot.onTake(p,stack);return original;
    }
}
