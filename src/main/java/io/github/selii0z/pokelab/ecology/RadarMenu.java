package io.github.selii0z.pokelab.ecology;
import io.github.selii0z.pokelab.LabContent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;

public final class RadarMenu extends AbstractContainerMenu {
    public static final int FIELDS=8;
    private final ContainerData data;
    private final ContainerLevelAccess access;
    public RadarMenu(int id,Inventory inventory){this(id,inventory,new SimpleContainerData(FIELDS),ContainerLevelAccess.NULL);}
    public RadarMenu(int id,Inventory inventory,ContainerData data,ContainerLevelAccess access){
        super(LabContent.RADAR_MENU.get(),id);checkContainerDataCount(data,FIELDS);this.data=data;this.access=access;addDataSlots(data);
    }
    public int energy(){return Math.max(0,Math.min(RadarMath.CAPACITY,data.get(0)));}
    public int status(){return data.get(1);}
    public String species(){return RadarMath.species(data.get(2));}
    public int dx(){return data.get(3);}
    public int dz(){return data.get(4);}
    public int seconds(){return Math.max(0,data.get(5));}
    public int band(){return Math.max(0,data.get(6));}
    public int weather(){return data.get(7);}
    @Override public boolean stillValid(Player player){
        return stillValid(access,player,LabContent.RADAR.get())&&(!(player instanceof ServerPlayer server)||RadarBlock.allowed(server));
    }
    @Override public ItemStack quickMoveStack(Player player,int index){return ItemStack.EMPTY;}
}
