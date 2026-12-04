package io.github.selii0z.pokelab.chromatology;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.neoforged.fml.ModList;

/** Optional native output, inspected against the supplied 0.11.7 NeoForge JAR.
 * No linkage to optional classes and no changes to native raid settings.
 * This is not a production or placement authorization.
 */
final class RaidDensNativeOutput {
    private RaidDensNativeOutput(){}
    static final String VERSION="0.11.7+1.21.1";
    private static final ResourceLocation RAID=ResourceLocation.parse(ExceptionalCrystallizationRules.RAID);
    private static final ResourceLocation SHARD=ResourceLocation.parse(ExceptionalCrystallizationRules.SHARD);
    static boolean versionMatches(){
        return ModList.get().getModContainerById("cobblemonraiddens")
            .map(mod->VERSION.equals(mod.getModInfo().getVersion().toString())).orElse(false);
    }
    private static <T extends Comparable<T>> boolean value(BlockState state,Property<T> property,String expected){
        return property.getName(state.getValue(property)).equals(expected);
    }
    private static boolean property(BlockState state,String name,String expected){
        for(Property<?> p:state.getProperties())if(p.getName().equals(name))return value(state,p,expected);
        return false;
    }
    static ItemStack freshCrystal(){
        if(!versionMatches()||!BuiltInRegistries.ITEM.containsKey(RAID)
                ||!BuiltInRegistries.BLOCK.containsKey(RAID)||!BuiltInRegistries.ITEM.containsKey(SHARD))return ItemStack.EMPTY;
        var item=BuiltInRegistries.ITEM.get(RAID);
        var shard=BuiltInRegistries.ITEM.get(SHARD);
        if(!(item instanceof BlockItem blockItem)||blockItem.getBlock()!=BuiltInRegistries.BLOCK.get(RAID)
                ||shard==Items.AIR||shard.getDefaultInstance().getMaxStackSize()!=1)return ItemStack.EMPTY;
        var state=blockItem.getBlock().defaultBlockState();
        if(!property(state,"is_active","true")||!property(state,"can_reset","true")
                ||!property(state,"cycle_mode","config")||!property(state,"is_natural","true")
                ||!property(state,"raid_type","stellar"))return ItemStack.EMPTY;
        // Exact same native default-instance route as RaidShardItem.use.
        // Never attach a boss, UUID, clears, reset_context or block state override.
        ItemStack result=item.getDefaultInstance();
        if(result.isEmpty()||result.getCount()!=1||result.has(DataComponents.BLOCK_ENTITY_DATA))return ItemStack.EMPTY;
        return result;
    }
}
