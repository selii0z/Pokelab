package io.github.selii0z.pokelab.incubation;
import io.github.selii0z.pokelab.LabContent;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Passive specialist storage: preserves complete original stacks. No ticker or timer mutation. */
public final class CryoEntity extends BlockEntity implements Container,MenuProvider {
    private final NonNullList<ItemStack> items=NonNullList.withSize(EmbryoReport.STORAGE_SLOTS,ItemStack.EMPTY);
    public CryoEntity(BlockPos pos,BlockState state){super(LabContent.CRYO_ENTITY.get(),pos,state);}
    @Override public int getContainerSize(){return items.size();}
    @Override public boolean isEmpty(){return items.stream().allMatch(ItemStack::isEmpty);}
    @Override public ItemStack getItem(int slot){return items.get(slot);}
    @Override public boolean canPlaceItem(int slot,ItemStack stack){return EmbryoReport.validSlot(slot)&&EggTimer.accepts(stack);}
    @Override public ItemStack removeItem(int slot,int amount){var result=ContainerHelper.removeItem(items,slot,amount);if(!result.isEmpty())setChanged();return result;}
    @Override public ItemStack removeItemNoUpdate(int slot){var result=ContainerHelper.takeItem(items,slot);if(!result.isEmpty())setChanged();return result;}
    @Override public void setItem(int slot,ItemStack stack){items.set(slot,stack);setChanged();}
    @Override public boolean stillValid(Player player){return Container.stillValidBlockEntity(this,player);}
    @Override public void clearContent(){items.clear();setChanged();}
    @Override public Component getDisplayName(){return Component.translatable("block.pokelab.cryostorage");}
    @Override public AbstractContainerMenu createMenu(int id,Inventory inventory,Player player){return new CryoMenu(id,inventory,this);}
    @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider lookup){super.saveAdditional(tag,lookup);ContainerHelper.saveAllItems(tag,items,lookup);}
    @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider lookup){super.loadAdditional(tag,lookup);items.clear();ContainerHelper.loadAllItems(tag,items,lookup);}
}
