package io.github.selii0z.pokelab.chromatology;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Read native components through the registry, not reflection or third-party classes. */
final class ExceptionalNativeIngredients {
    private static final ResourceLocation ENERGY=ResourceLocation.parse("cobblemonraiddens:raid_energy");
    private ExceptionalNativeIngredients(){}
    static ExceptionalIngredientPolicy.Result check(String expected,ItemStack stack){
        var key=ResourceLocation.tryParse(expected);
        var registry=BuiltInRegistries.ITEM;
        boolean known=key!=null&&registry.containsKey(key)&&registry.get(key)!=Items.AIR;
        String actual=stack.isEmpty()?"":registry.getKey(stack.getItem()).toString();
        if(!known||!expected.equals(actual))
            return ExceptionalIngredientPolicy.check(expected,actual,known,false,null);
        var def=stack.getItem().getDefaultInstance();
        boolean same=ItemStack.isSameItemSameComponents(stack,def);
        Integer charge=null;
        if(ExceptionalCrystallizationRules.SHARD.equals(expected)&&RaidDensNativeOutput.versionMatches()
                &&BuiltInRegistries.DATA_COMPONENT_TYPE.containsKey(ENERGY)){
            var type=BuiltInRegistries.DATA_COMPONENT_TYPE.get(ENERGY);
            Object value=stack.get(type);
            Object initial=def.get(type);
            if(value instanceof Integer n&&Integer.valueOf(0).equals(initial))charge=n;
        }
        return ExceptionalIngredientPolicy.check(expected,actual,true,same,charge);
    }
}
