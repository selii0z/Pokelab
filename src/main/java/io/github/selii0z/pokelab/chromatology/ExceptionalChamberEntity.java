package io.github.selii0z.pokelab.chromatology;

import io.github.selii0z.pokelab.LabContent;
import io.github.selii0z.pokelab.security.MachineAccess;
import io.github.selii0z.pokelab.security.SecuredMachine;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Sole controller. Production uses survival defaults and server-side compatibility gates. */
public final class ExceptionalChamberEntity extends BlockEntity implements SecuredMachine,net.minecraft.world.MenuProvider {
    private final MachineAccess access=new MachineAccess();
    private final ExceptionalChamberStorage storage=new ExceptionalChamberStorage(this::setChanged);
    private final io.github.selii0z.pokelab.energy.TransferBudget inbound=new io.github.selii0z.pokelab.energy.TransferBudget(ExceptionalChamberStorage.RECEIVE);
    private final net.neoforged.neoforge.energy.IEnergyStorage inputPort=new net.neoforged.neoforge.energy.IEnergyStorage(){
        @Override public int receiveEnergy(int amount,boolean simulate){
            if(amount<=0||!canReceive())return 0;
            long now=level.getGameTime();
            int accepted=storage.receive(inbound.offer(now,amount),simulate);
            if(!simulate)inbound.spend(now,accepted);
            return accepted;
        }
        @Override public int extractEnergy(int amount,boolean simulate){return 0;}
        @Override public int getEnergyStored(){return portLive()?storage.energy():0;}
        @Override public int getMaxEnergyStored(){return ExceptionalChamberStorage.CAPACITY;}
        @Override public boolean canReceive(){return portLive();}
        @Override public boolean canExtract(){return false;}
    };
    private boolean portLive(){
        return level instanceof net.minecraft.server.level.ServerLevel server
            &&server.getServer().isSameThread()&&intact()&&access.external();
    }
    /** Every direction uses the same receive-only buffer and tick allowance. */
    public net.neoforged.neoforge.energy.IEnergyStorage energyPort(net.minecraft.core.Direction side){
        if(!portSide(side))return null;
        return new net.neoforged.neoforge.energy.IEnergyStorage(){
            @Override public int receiveEnergy(int amount,boolean simulate){return canReceive()?inputPort.receiveEnergy(amount,simulate):0;}
            @Override public int extractEnergy(int amount,boolean simulate){return 0;}
            @Override public int getEnergyStored(){return canReceive()?inputPort.getEnergyStored():0;}
            @Override public int getMaxEnergyStored(){return inputPort.getMaxEnergyStored();}
            @Override public boolean canReceive(){return inputPort.canReceive()&&portSide(side);}
            @Override public boolean canExtract(){return false;}
        };
    }
    private boolean portSide(net.minecraft.core.Direction side){
        return getBlockState().getBlock() instanceof ExceptionalChamberBlock;
    }
    public static void tick(net.minecraft.world.level.Level level,BlockPos pos,BlockState state,ExceptionalChamberEntity machine){
        if(level.isClientSide)return;
        if(!machine.intact()){machine.updateVisual(level,pos,ExceptionalChamberVisual.OFF);return;}
        if(machine.storage.locked()){
        var recipe=machine.activeRecipe();
        var gate=machine.cycleGate(recipe);
        var before=machine.storage.state();
        // Eligibility is evaluated lazily only on resume/completion, not each production tick.
        var eligible=new java.util.function.Predicate<ExceptionalCycle.Stack>(){
            private java.util.function.Predicate<ExceptionalCycle.Stack> cached;
            @Override public boolean test(ExceptionalCycle.Stack stack){
                if(cached==null)cached=machine.storage.qualifiedInputs(level.registryAccess());
                return cached.test(stack);
            }
        };
        machine.storage.tick(recipe,gate,eligible,level.registryAccess());
        if(before!=ExceptionalChamberStorage.State.COMPLETE&&machine.storage.state()==ExceptionalChamberStorage.State.COMPLETE)
            io.github.selii0z.pokelab.sound.LabSounds.complete(level,pos,.9f);
        }
        int mode=ExceptionalChamberVisual.mode(true,machine.storage.locked(),
            machine.storage.state()==ExceptionalChamberStorage.State.RUNNING,
            !machine.storage.outputEmpty(),machine.energy());
        machine.updateVisual(level,pos,mode);
        long now=level.getGameTime(),key=pos.asLong();
        if(ExceptionalChamberEffects.humTick(now,key,ExceptionalChamberVisual.moving(mode)))
            io.github.selii0z.pokelab.sound.LabSounds.play(level,pos,io.github.selii0z.pokelab.sound.LabSounds.EXCEPTIONAL_HUM,mode==ExceptionalChamberVisual.WORKING?.24f:.18f,mode==ExceptionalChamberVisual.WORKING?1f:.82f);
        if(ExceptionalChamberEffects.chimeTick(now,key,mode==ExceptionalChamberVisual.STANDBY))
            io.github.selii0z.pokelab.sound.LabSounds.play(level,pos,io.github.selii0z.pokelab.sound.LabSounds.EXCEPTIONAL_CHIME,.16f,1.22f);
    }
    private void updateVisual(net.minecraft.world.level.Level level,BlockPos pos,int mode){
        BlockState current=level.getBlockState(pos);
        if(!(current.getBlock() instanceof ExceptionalChamberBlock)||!ExceptionalChamberBlockBase.controller(current))return;
        boolean powered=mode==ExceptionalChamberVisual.STANDBY||mode==ExceptionalChamberVisual.WORKING;
        BlockState next=current.setValue(ExceptionalChamberBlock.POWERED,powered).setValue(ExceptionalChamberBlock.VISUAL,mode);
        if(next!=current)level.setBlock(pos,next,net.minecraft.world.level.block.Block.UPDATE_CLIENTS);
    }
    private static final net.minecraft.core.particles.DustParticleOptions VIOLET=new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(.72f,.28f,.98f),.65f);
    private static final net.minecraft.core.particles.DustParticleOptions PALE=new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(.93f,.68f,1f),.4f);
    public static void clientTick(net.minecraft.world.level.Level level,BlockPos pos,BlockState state,ExceptionalChamberEntity machine){
        if(!level.isClientSide||!machine.intact())return;
        int mode=state.getValue(ExceptionalChamberBlock.VISUAL);
        int count=ExceptionalChamberVisual.particles(level.getGameTime(),pos.asLong(),mode);
        if(count==0)return;
        var front=state.getValue(ExceptionalChamberBlockBase.FACING);
        double x=pos.getX()+.5-front.getStepX(),z=pos.getZ()+.5-front.getStepZ();
        double angle=Math.floorMod(level.getGameTime(),240L)*Math.PI/60;
        var random=level.random;
        for(int i=0;i<count;i++){
            double theta=angle+i*Math.PI/2;
            if(mode==ExceptionalChamberVisual.READY)
                level.addParticle(net.minecraft.core.particles.ParticleTypes.HAPPY_VILLAGER,x+.45*Math.cos(theta),pos.getY()+1.5,z+.45*Math.sin(theta),0,.01,0);
            else if(i<2)
                level.addParticle(VIOLET,x+.65*Math.cos(theta),pos.getY()+.92+i*1.16,z+.65*Math.sin(theta),0,.008,0);
            else
                level.addParticle(PALE,x+(random.nextDouble()-.5)*.8,pos.getY()+1.3+random.nextDouble()*.4,z+(random.nextDouble()-.5)*.8,0,.014,0);
        }
    }
    public ExceptionalChamberEntity(BlockPos pos,BlockState state){
        super(LabContent.EXCEPTIONAL_CHAMBER_ENTITY.get(),pos,state);
    }
    @Override public MachineAccess security(){return access;}
    @Override public boolean productionResearch(ServerPlayer player){return io.github.selii0z.pokelab.research.ResearchData.get(player.serverLevel().getServer()).read(player.getUUID()).unlocked().contains(io.github.selii0z.pokelab.research.Technology.EXCEPTIONAL_CRYSTALLIZATION);}
    public boolean intact(){
        return level!=null&&!isRemoved()&&level.hasChunkAt(worldPosition)
            &&level.getBlockEntity(worldPosition)==this
            &&level.getBlockState(worldPosition).getBlock() instanceof ExceptionalChamberBlock block
            &&block.complete(level,worldPosition,level.getBlockState(worldPosition));
    }
    public boolean canInspect(Player player){
        return level!=null&&!level.isClientSide&&player.level()==level&&player.isAlive()
            &&!player.isSpectator()&&player.distanceToSqr(worldPosition.getX()+.5,worldPosition.getY()+.5,worldPosition.getZ()+.5)<=64
            &&intact()&&access.accesses(player);
    }
    @Override public net.minecraft.network.chat.Component getDisplayName(){return net.minecraft.network.chat.Component.translatable("block.pokelab.exceptional_chamber");}
    @Override public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int id,net.minecraft.world.entity.player.Inventory inv,Player player){
        return canInspect(player)?new ExceptionalChamberMenu(id,inv,this):null;
    }
    boolean locked(){return storage.locked();}
    private ExceptionalCrystallizationRules.Recipe recipe(int index){
        return index>=0&&index<ExceptionalRecipeGuide.PREVIEW.size()?ExceptionalRecipeGuide.PREVIEW.get(index):null;
    }
    private ExceptionalCrystallizationRules.Recipe activeRecipe(){
        for(var r:ExceptionalRecipeGuide.PREVIEW)if(r.id().equals(storage.recipeId()))return r;
        return null;
    }
    int activeIndex(){var r=activeRecipe();return r==null?-1:ExceptionalRecipeGuide.PREVIEW.indexOf(r);}
    int cycleState(){return storage.state().ordinal();}
    private boolean dependencies(ExceptionalCrystallizationRules.Recipe recipe){
        if(recipe==null||!RaidDensNativeOutput.versionMatches()
            ||!net.neoforged.fml.ModList.get().isLoaded("pokecontracts"))return false;
        if(!recipe.available(ExceptionalChamberStorage::registered,true))return false;
        var shard=net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse(ExceptionalCrystallizationRules.SHARD)).getDefaultInstance();
        if(ExceptionalNativeIngredients.check(ExceptionalCrystallizationRules.SHARD,shard)!=ExceptionalIngredientPolicy.Result.ELIGIBLE)return false;
        var result=ExceptionalChamberStorage.output(recipe.output());
        return !result.isEmpty()&&result.getCount()==1;
    }
    private boolean raidAllowed(ExceptionalCrystallizationRules.Recipe r){
        return r!=null&&(!r.requiresRaidPlacement()||ExceptionalChamberConfig.NATIVE_RAID_TEST.get());
    }
    private ExceptionalCycle.Gate cycleGate(ExceptionalCrystallizationRules.Recipe r){
        // Research was verified on the server before reserving ingredients.
        // Reopening the GUI or disconnecting does not revoke a legitimate cycle.
        boolean enabled=ExceptionalChamberConfig.ENABLED.get()&&!access.productionHeld();
        return new ExceptionalCycle.Gate(true,enabled,enabled&&dependencies(r),raidAllowed(r),storage.outputEmpty());
    }
    ExceptionalProductionPolicy.Decision startDecision(Player p,int index){
        var r=recipe(index);
        boolean allowed=r!=null&&canInspect(p)&&access.configures(p);
        boolean researched=p instanceof ServerPlayer server&&allowed&&productionResearch(server);
        boolean enabled=ExceptionalChamberConfig.ENABLED.get();
        boolean preflight=enabled&&allowed&&researched&&!storage.locked()&&!access.productionHeld()&&storage.outputEmpty();
        boolean deps=preflight&&dependencies(r);
        boolean ready=deps&&raidAllowed(r)&&storage.enoughInputs(r);
        return ExceptionalProductionPolicy.decide(new ExceptionalProductionPolicy.Checks(allowed,storage.locked(),access.productionHeld(),storage.outputEmpty(),
            researched,enabled,deps,r!=null&&r.requiresRaidPlacement(),raidAllowed(r),ready,r!=null&&storage.energy()>=r.energyPerTick()));
    }
    boolean startCycle(Player p,int index,long revision){
        if(storage.revision()!=revision||startDecision(p,index)!=ExceptionalProductionPolicy.Decision.READY)return false;
        var r=recipe(index);
        boolean started;
        try{
            started=storage.start(r,cycleGate(r),storage.qualifiedInputs(level.registryAccess()),level.registryAccess());
        }catch(RuntimeException ex){return false;}
        if(started)io.github.selii0z.pokelab.sound.LabSounds.start(level,worldPosition,.85f);
        return started;
    }
    boolean canConfigurePower(Player p){return canInspect(p)&&access.manages(p);}
    boolean powerEnabled(){return access.external();}
    boolean setPower(Player p,boolean enabled){
        if(!(p instanceof ServerPlayer server)||!canConfigurePower(p))return false;
        access.setExternal(enabled);
        access.record(server,io.github.selii0z.pokelab.security.MachineAudit.Kind.PIPES,enabled?"1":"0");
        setChanged();return true;
    }
    long reservationRevision(){return storage.revision();}
    boolean canRecover(Player p){
        return canInspect(p)&&access.manages(p)&&storage.locked();
    }
    boolean recover(Player p,long expectedRevision){
        if(!canRecover(p)||expectedRevision!=storage.revision())return false;
        // Ingredients were reserved, never debited. Spent FE are not refunded.
        storage.cancel();return true;
    }
    ItemStack item(int slot){return storage.item(slot);}
    boolean setInput(Player p,int slot,ItemStack value){return canInspect(p)&&storage.setInput(slot,value);}
    ItemStack takeOutput(Player p,int amount){return canInspect(p)?storage.takeOutput(amount):ItemStack.EMPTY;}
    public net.neoforged.neoforge.items.IItemHandler automationItems(){
        return new net.neoforged.neoforge.items.IItemHandler(){
            private boolean live(){return portLive()&&!storage.locked()&&!access.productionHeld();}
            private boolean valid(int i){return i>=0&&i<ExceptionalChamberStorage.INPUTS;}
            public int getSlots(){return ExceptionalChamberStorage.INPUTS;}
            public int getSlotLimit(int i){return valid(i)?64:0;}
            public ItemStack getStackInSlot(int i){return live()&&valid(i)?storage.item(i):ItemStack.EMPTY;}
            public boolean isItemValid(int i,ItemStack s){
                if(!live()||!valid(i)||s.isEmpty())return false;
                String id=net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(s.getItem()).toString();
                return ExceptionalRecipeGuide.PREVIEW.stream().anyMatch(r->r.ingredients().stream().anyMatch(a->a.item().equals(id)))
                    &&ExceptionalNativeIngredients.check(id,s)==ExceptionalIngredientPolicy.Result.ELIGIBLE;
            }
            public ItemStack insertItem(int i,ItemStack s,boolean simulate){
                if(!isItemValid(i,s))return s;var old=storage.item(i);
                if(!old.isEmpty()&&!ItemStack.isSameItemSameComponents(old,s))return s;
                int n=Math.min(s.getCount(),Math.max(0,Math.min(64,s.getMaxStackSize())-old.getCount()));
                if(n<=0)return s;
                if(!simulate&&!storage.setInput(i,s.copyWithCount(old.getCount()+n)))return s;
                return n==s.getCount()?ItemStack.EMPTY:s.copyWithCount(s.getCount()-n);
            }
            public ItemStack extractItem(int i,int n,boolean simulate){return ItemStack.EMPTY;}
        };
    }
    public int energy(){return storage.energy();}
    public int progress(){return storage.progress();}
    void releaseInventory(){
        if(level==null||level.isClientSide)return;
        // Detach all real items before spawning any drops; the checkpoint is not inventory.
        for(ItemStack item:storage.drain())net.minecraft.world.Containers.dropItemStack(level,
            worldPosition.getX()+.5,worldPosition.getY()+.5,worldPosition.getZ()+.5,item);
    }
    @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider lookup){
        super.saveAdditional(tag,lookup);access.save(tag);storage.save(tag,lookup);
    }
    @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider lookup){
        super.loadAdditional(tag,lookup);access.load(tag);storage.load(tag,lookup);
    }
}
