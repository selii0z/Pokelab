package io.github.selii0z.pokelab.energy;
import io.github.selii0z.pokelab.LabContent;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;

public final class GeneratorEntity extends BlockEntity implements net.minecraft.world.Container,net.minecraft.world.MenuProvider {
    public static final int CAPACITY=GeneratorRules.CAPACITY, RATE=GeneratorRules.RATE, BURN_TICKS=GeneratorRules.BURN_TICKS, OUTPUT=GeneratorRules.OUTPUT;
    private final LabEnergyStorage energy=new LabEnergyStorage(CAPACITY,0,OUTPUT,this::setChanged);
    private final TransferBudget outbound=new TransferBudget(OUTPUT);
    private final LiveEnergyPort port=new LiveEnergyPort(this,energy,()->false,()->true,null,outbound);
    public net.neoforged.neoforge.energy.IEnergyStorage port(){return port;}
    private int burn,burnTotal=GeneratorRules.BURN_TICKS;
    private int lava;
    public int lava(){return lava;}
    public int burnTotal(){return burnTotal;}
    private boolean enabled=true;
    private final NonNullList<net.minecraft.world.item.ItemStack> fuel=NonNullList.withSize(GeneratorRules.SLOTS+1,net.minecraft.world.item.ItemStack.EMPTY);
    public GeneratorEntity(BlockPos pos,BlockState state){super(LabContent.GENERATOR_ENTITY.get(),pos,state);}
    public LabEnergyStorage energy(){return energy;}
    public static boolean accepts(net.minecraft.world.item.ItemStack stack){return !stack.isEmpty()&&(stack.is(net.minecraft.world.item.Items.COAL)||stack.is(net.minecraft.world.item.Items.CHARCOAL)||stack.is(net.minecraft.world.item.Items.COAL_BLOCK)||stack.is(net.minecraft.world.item.Items.LAVA_BUCKET));}
    private static int fuelTicks(net.minecraft.world.item.ItemStack s){return !accepts(s)?0:s.is(net.minecraft.world.item.Items.COAL_BLOCK)?GeneratorRules.BLOCK_TICKS:s.is(net.minecraft.world.item.Items.LAVA_BUCKET)?GeneratorRules.LAVA_TICKS:BURN_TICKS;}
    private int queued(){int ticks=0;for(int i=0;i<GeneratorRules.SLOTS;i++)ticks+=fuelTicks(fuel.get(i))*fuel.get(i).getCount();return ticks;}
    public int burn(){return burn;}
    public int remaining(){return GeneratorRules.total(burn,queued(),lava);}
    public boolean enabled(){return enabled;}
    public void toggle(){enabled=!enabled;setChanged();}
    private void igniteNext(){
        for(int i=0;i<GeneratorRules.SLOTS;i++){
            var stack=fuel.get(i);if(!accepts(stack))continue;
            int ticks=fuelTicks(stack);
            if(stack.is(net.minecraft.world.item.Items.LAVA_BUCKET)){
                var empty=fuel.get(GeneratorRules.RETURN_SLOT);
                if(!empty.isEmpty()&&(!empty.is(net.minecraft.world.item.Items.BUCKET)||empty.getCount()>=empty.getMaxStackSize()))continue;
                fuel.set(GeneratorRules.RETURN_SLOT,new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BUCKET,empty.getCount()+1));
            }
            stack.shrink(1);burn=burnTotal=ticks;setChanged();return;
        }
        if(lava>=1000){lava-=1000;burn=burnTotal=GeneratorRules.LAVA_TICKS;setChanged();}
    }
    @Override public int getContainerSize(){return fuel.size();}
    @Override public boolean isEmpty(){return fuel.stream().allMatch(net.minecraft.world.item.ItemStack::isEmpty);}
    @Override public net.minecraft.world.item.ItemStack getItem(int i){return fuel.get(i);}
    @Override public net.minecraft.world.item.ItemStack removeItem(int i,int amount){var result=net.minecraft.world.ContainerHelper.removeItem(fuel,i,amount);if(!result.isEmpty())setChanged();return result;}
    @Override public net.minecraft.world.item.ItemStack removeItemNoUpdate(int i){var result=net.minecraft.world.ContainerHelper.takeItem(fuel,i);if(!result.isEmpty())setChanged();return result;}
    @Override public void setItem(int i,net.minecraft.world.item.ItemStack stack){stack.limitSize(Math.min(getMaxStackSize(),stack.getMaxStackSize()));fuel.set(i,stack);setChanged();}
    @Override public boolean canPlaceItem(int i,net.minecraft.world.item.ItemStack stack){return i>=0&&i<GeneratorRules.SLOTS&&accepts(stack);}
    @Override public void clearContent(){fuel.clear();setChanged();}
    @Override public boolean stillValid(net.minecraft.world.entity.player.Player p){return net.minecraft.world.Container.stillValidBlockEntity(this,p);}
    @Override public Component getDisplayName(){return Component.translatable("block.pokelab.thermal_generator");}
    @Override public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int id,net.minecraft.world.entity.player.Inventory inv,net.minecraft.world.entity.player.Player player){return new GeneratorMenu(id,inv,this);}

    public int fillLava(int amount,boolean simulate){
        int n=Math.min(Math.max(0,amount),GeneratorRules.TANK-lava);
        if(n>0&&!simulate){lava+=n;setChanged();}return n;
    }
    public void report(ServerPlayer player){player.sendSystemMessage(Component.translatable("pokelab.generator.status",energy.getEnergyStored(),CAPACITY,burn));}
    public static void tick(Level level,BlockPos pos,BlockState state,GeneratorEntity machine){
        if(level.isClientSide)return;
        // Pause fuel consumption when the buffer is full. Generate only whole ticks.
        if(machine.enabled&&machine.burn==0&&GeneratorRules.room(machine.energy.getEnergyStored()))machine.igniteNext();
        boolean active=machine.enabled&&machine.burn>0&&GeneratorRules.room(machine.energy.getEnergyStored());
        if(active){if(machine.burn==machine.burnTotal)io.github.selii0z.pokelab.sound.LabSounds.start(level,pos,0.75f);machine.energy.generate(RATE);machine.burn--;machine.setChanged();if(machine.burn==0)io.github.selii0z.pokelab.sound.LabSounds.complete(level,pos,0.75f);}
        long now=level.getGameTime();
        int moved=EnergyNetwork.push(level,pos,Direction.values(),machine.energy,machine.outbound.remaining(now),true);
        machine.outbound.spend(now,moved);
        io.github.selii0z.pokelab.sound.LabSounds.ambient(level,pos,active,io.github.selii0z.pokelab.sound.LabSounds.GENERATOR,0.85f);
        if(state.getValue(GeneratorBlock.ACTIVE)!=active)level.setBlock(pos,state.setValue(GeneratorBlock.ACTIVE,active),3);
    }
    @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider lookup){super.saveAdditional(tag,lookup);tag.putInt("energy",energy.getEnergyStored());tag.putInt("burn",burn);tag.putInt("burnTotal",burnTotal);tag.putInt("lava",lava);tag.putBoolean("enabled",enabled);net.minecraft.world.ContainerHelper.saveAllItems(tag,fuel,lookup);}
    @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider lookup){super.loadAdditional(tag,lookup);energy.restore(tag.getInt("energy"));burn=Math.clamp(tag.getInt("burn"),0,GeneratorRules.MAX_BURN);burnTotal=Math.clamp(tag.contains("burnTotal")?tag.getInt("burnTotal"):BURN_TICKS,Math.max(1,burn),GeneratorRules.MAX_BURN);lava=Math.clamp(tag.getInt("lava"),0,GeneratorRules.TANK);enabled=!tag.contains("enabled")||tag.getBoolean("enabled");fuel.clear();net.minecraft.world.ContainerHelper.loadAllItems(tag,fuel,lookup);}
}
