package io.github.selii0z.pokelab.incubation;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** Native egg timer bridge: exact ATM item ID, or the legacy Cobbreeding format.
 * Never constructs a Pokemon or changes species, IVs, nature, or other components.
 */
public final class EggTimer {
    private static final ResourceLocation TIMER=ResourceLocation.fromNamespaceAndPath("cobbreeding","timer");
    private static final ResourceLocation SECOND=ResourceLocation.fromNamespaceAndPath("cobbreeding","second");
    private static final ResourceLocation ATM_EGG=ResourceLocation.fromNamespaceAndPath("allthemons","pokemon_egg");
    private static final ResourceLocation ATM_TIME=ResourceLocation.fromNamespaceAndPath("allthemons","egg_time");
    private static final ResourceLocation ATM_SPECIES=ResourceLocation.fromNamespaceAndPath("allthemons","species");
    private EggTimer(){}
    public static boolean isAtmEgg(ItemStack stack){return !stack.isEmpty()&&ATM_EGG.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()));}
    public static Object component(ItemStack stack,ResourceLocation id){
        var type=BuiltInRegistries.DATA_COMPONENT_TYPE.get(id);
        return type==null?null:stack.get(type);
    }
    private static ResourceLocation timerId(ItemStack stack){
        if(stack.isEmpty())return null;
        if(isAtmEgg(stack)){
            Object species=component(stack,ATM_SPECIES);
            Object time=component(stack,ATM_TIME);
            if(!(species instanceof ResourceLocation location)||location.getPath().isBlank()||!(time instanceof Integer ticks)||ticks<0)return null;
            return ATM_TIME;
        }
        if(!"cobbreeding".equals(BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace()))return null;
        return component(stack,TIMER) instanceof Integer&&component(stack,SECOND) instanceof Integer?TIMER:null;
    }
    public static int remaining(ItemStack stack){
        if(stack.getCount()!=1)return -1;
        var id=timerId(stack);
        return id==null?-1:Math.max(0,(Integer)component(stack,id));
    }
    /** Insertion validates the data format independently of stack size. Each slot still holds one egg. */
    public static boolean accepts(ItemStack stack){return timerId(stack)!=null;}
    @SuppressWarnings("unchecked")
    public static boolean advance(ItemStack stack,int amount){
        int current=remaining(stack);
        if(current<=0||amount<=0)return false;
        var timer=(DataComponentType<Integer>)BuiltInRegistries.DATA_COMPONENT_TYPE.get(timerId(stack));
        stack.set(timer,IncubationMath.remaining(current,amount));
        return true;
    }
}
