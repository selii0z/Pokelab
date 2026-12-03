package io.github.selii0z.pokelab.machine;
import io.github.selii0z.pokelab.LabContent;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class SynthesizerMenu extends AbstractContainerMenu {
    private static final int MACHINE_SLOTS=9, PLAYER_END=45;
    private final Container machine;
    private final DataSlot progress,energy;
    private final net.minecraft.world.inventory.ContainerData config=new net.minecraft.world.inventory.SimpleContainerData(5);
    private final Player viewer;
    // Client-only mirror, synchronized by vanilla menu packets.
    public SynthesizerMenu(int id,Inventory inventory){this(id,inventory,new SimpleContainer(MACHINE_SLOTS),DataSlot.standalone(),DataSlot.standalone());}
    public SynthesizerMenu(int id,Inventory inventory,Container machine,DataSlot progress,DataSlot energy){
        super(LabContent.SYNTHESIZER_MENU.get(),id);
        checkContainerSize(machine,MACHINE_SLOTS);
        this.machine=machine;this.progress=progress;this.energy=energy;this.viewer=inventory.player;
        machine.startOpen(inventory.player);
        for(int i=0;i<MACHINE_SLOTS;i++) addMachineSlot(i,SynthesizerLayout.machineX(i),SynthesizerLayout.machineY(i));
        for(int row=0;row<3;row++)for(int col=0;col<9;col++)addSlot(new Slot(inventory,9+row*9+col,SynthesizerLayout.playerX(row*9+col),SynthesizerLayout.playerY(row*9+col)));
        for(int col=0;col<9;col++)addSlot(new Slot(inventory,col,SynthesizerLayout.playerX(27+col),SynthesizerLayout.playerY(27+col)));
        addDataSlot(progress);addDataSlot(energy);addDataSlots(config);
    }
    private void addMachineSlot(int index,int x,int y){
        addSlot(new Slot(machine,index,x,y){
            @Override public boolean mayPlace(ItemStack stack){return accepts(index,stack);}
        });
    }
    public static boolean accepts(int index,ItemStack stack){
        return switch(index){
            case 0 -> stack.is(LabContent.SAMPLE.get());
            case 1 -> stack.is(Items.BLAZE_POWDER);
            case 2 -> stack.is(Items.REDSTONE);
            case 3,4,5,6,7 -> true;
            default -> false;
        };
    }
    private boolean canConfigure(net.minecraft.server.level.ServerPlayer p){
        return machine instanceof SynthesizerEntity be&&be.security().configures(p)&&io.github.selii0z.pokelab.research.ResearchData.get(p.serverLevel().getServer()).read(p.getUUID()).unlocked().contains(io.github.selii0z.pokelab.research.Technology.ENGINEERING);
    }
    @Override public void broadcastChanges(){
        if(!viewer.level().isClientSide&&!stillValid(viewer))return;
        if(machine instanceof SynthesizerEntity be&&viewer instanceof net.minecraft.server.level.ServerPlayer p){
            config.set(0,be.automatic()?1:0);config.set(1,canConfigure(p)?1:0);config.set(2,be.faceMask());config.set(3,be.redstoneMode());config.set(4,be.signalPermits()?1:0);
        }
        super.broadcastChanges();
    }
    @Override public boolean clickMenuButton(Player p,int id){
        if(p!=viewer||p.isSpectator()||!(p instanceof net.minecraft.server.level.ServerPlayer server)||!(machine instanceof SynthesizerEntity be)||!stillValid(p)||!canConfigure(server))return false;
        if(id==1){be.toggleAutomatic();be.security().record(server,io.github.selii0z.pokelab.security.MachineAudit.Kind.AUTO,be.automatic()?"1":"0");be.setChanged();return true;}
        if(id>=10&&id<16){be.cycleFace(id-10);be.security().record(server,io.github.selii0z.pokelab.security.MachineAudit.Kind.FACE,(id-10)+":"+io.github.selii0z.pokelab.automation.AutomationConfig.role(be.faceMask(),id-10));be.setChanged();return true;}
        if(id==16){be.cycleRedstone();be.security().record(server,io.github.selii0z.pokelab.security.MachineAudit.Kind.REDSTONE,Integer.toString(be.redstoneMode()));be.setChanged();return true;}
        return false;
    }
    public boolean automatic(){return config.get(0)!=0;}
    public boolean canConfigure(){return config.get(1)!=0;}
    public int faceRole(int i){return io.github.selii0z.pokelab.automation.AutomationConfig.role(config.get(2),i);}
    public int redstoneMode(){return config.get(3);}
    public boolean signalPermits(){return config.get(4)!=0;}
    public int energy(){return Math.max(0,Math.min(SynthesizerEntity.ENERGY_CAPACITY,energy.get()));}
    public int progress(){return Math.max(0,Math.min(ProcessingCycle.DURATION,progress.get()));}
    @Override public boolean stillValid(Player player){return machine.stillValid(player);}
    @Override public void removed(Player player){super.removed(player);machine.stopOpen(player);}
    @Override public void clicked(int slot,int button,net.minecraft.world.inventory.ClickType type,Player p){
        if(!p.level().isClientSide&&(!stillValid(p)||p.isSpectator()))return;
        super.clicked(slot,button,type,p);
    }
    @Override public ItemStack quickMoveStack(Player player,int index){
        if(!player.level().isClientSide&&(!stillValid(player)||player.isSpectator()))return ItemStack.EMPTY;
        if(index<0||index>=slots.size())return ItemStack.EMPTY;
        Slot slot=slots.get(index);
        if(!slot.hasItem()||!slot.mayPickup(player))return ItemStack.EMPTY;
        ItemStack stack=slot.getItem(),original=stack.copy();
        if(index<MACHINE_SLOTS){
            if(!moveItemStackTo(stack,MACHINE_SLOTS,PLAYER_END,true))return ItemStack.EMPTY;
        }else{
            int target=stack.is(LabContent.SAMPLE.get())?0:stack.is(Items.BLAZE_POWDER)?1:stack.is(Items.REDSTONE)?2:-1;
            if(target>=0) moveItemStackTo(stack,target,target+1,false);
            if(!stack.isEmpty())moveItemStackTo(stack,3,8,false);
        }
        if(stack.getCount()==original.getCount())return ItemStack.EMPTY;
        if(stack.isEmpty())slot.set(ItemStack.EMPTY);else slot.setChanged();
        slot.onTake(player,stack);
        return original;
    }
}
