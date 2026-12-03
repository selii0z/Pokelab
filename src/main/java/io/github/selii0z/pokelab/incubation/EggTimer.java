package io.github.selii0z.pokelab.incubation;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** Optional component bridge. Unknown egg formats are rejected; never decrypt or rewrite genetics. */
public final class EggTimer {
    private static final ResourceLocation TIMER=ResourceLocation.fromNamespaceAndPath("cobbreeding","timer");
    private static final ResourceLocation SECOND=ResourceLocation.fromNamespaceAndPath("cobbreeding","second");
    private EggTimer(){}
    public static int remaining(ItemStack stack){
        if(stack.isEmpty()||stack.getCount()!=1||!"cobbreeding".equals(BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace()))return -1;
        var timer=BuiltInRegistries.DATA_COMPONENT_TYPE.get(TIMER);
        var second=BuiltInRegistries.DATA_COMPONENT_TYPE.get(SECOND);
        if(timer==null||second==null)return -1;
        Object ticks=stack.get(timer),sub=stack.get(second);
        if(!(ticks instanceof Integer value)||!(sub instanceof Integer))return -1;
        return Math.max(0,value);
    }
    public static boolean accepts(ItemStack stack){return remaining(stack)>=0;}
    @SuppressWarnings("unchecked")
    public static boolean advance(ItemStack stack,int amount){
        int current=remaining(stack);
        if(current<=0||amount<=0)return false;
        var timer=(DataComponentType<Integer>)BuiltInRegistries.DATA_COMPONENT_TYPE.get(TIMER);
        stack.set(timer,IncubationMath.remaining(current,amount));
        return true;
    }
}
