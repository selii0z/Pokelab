package io.github.selii0z.pokelab.client;

import io.github.selii0z.pokelab.chromatology.ExceptionalRecipeGuide;
import io.github.selii0z.pokelab.paleontology.CleaningRules;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import java.util.ArrayList;
import java.util.List;

/** Client-only JEI catalogue. Informational: no recipe transfer or server-side crafting authority. */
@JeiPlugin
public final class PokelabJeiPlugin implements IModPlugin {
    private static ResourceLocation id(String path){return ResourceLocation.fromNamespaceAndPath("pokelab",path);}
    private static ItemStack stack(String name,int count){
        var key=ResourceLocation.tryParse(name);
        if(key==null||!BuiltInRegistries.ITEM.containsKey(key))return ItemStack.EMPTY;
        var item=BuiltInRegistries.ITEM.get(key);
        return item==Items.AIR?ItemStack.EMPTY:new ItemStack(item,count);
    }
    private record Entry(String id,Component label,List<ItemStack> inputs,ItemStack output,int ticks,long energy,Component note){
        boolean available(){return !output.isEmpty()&&inputs.stream().noneMatch(ItemStack::isEmpty);}
    }
    private static final String[] MACHINES={"thermal_synthesizer","biomaterial_purifier","dna_extractor","chromatic_crystallizer","sediment_cleaner","exceptional_chamber"};
    private static final List<RecipeType<Entry>> TYPES=java.util.Arrays.stream(MACHINES).map(n->RecipeType.create("pokelab",n,Entry.class)).toList();
    @Override public ResourceLocation getPluginUid(){return id("recipes");}
    @Override public void registerCategories(IRecipeCategoryRegistration registration){
        var gui=registration.getJeiHelpers().getGuiHelper();
        for(int i=0;i<MACHINES.length;i++)registration.addRecipeCategories(new Category(gui,TYPES.get(i),MACHINES[i]));
    }
    @Override public void registerRecipeCatalysts(IRecipeCatalystRegistration registration){
        for(int i=0;i<MACHINES.length;i++){
            var machine=stack("pokelab:"+MACHINES[i],1);
            if(!machine.isEmpty())registration.addRecipeCatalyst(machine,TYPES.get(i));
        }
    }
    @Override public void registerRecipes(IRecipeRegistration registration){
        var guides=List.of(ProductionGuide.thermal(),ProductionGuide.purification(),ProductionGuide.extraction(),ProductionGuide.crystallization());
        for(int i=0;i<guides.size();i++){
            List<Entry> recipes=new ArrayList<>();int n=0;
            for(var r:guides.get(i).recipes()){
                var inputs=java.util.Arrays.stream(r.inputs()).map(ProductionGuide.Ingredient::stack).toList();
                recipes.add(new Entry(MACHINES[i]+"_"+n++,Component.translatable(r.label()),inputs,r.output().stack(),r.ticks(),(long)r.ticks()*r.cost(),Component.translatable("pokelab.jei.research")));
            }
            registration.addRecipes(TYPES.get(i),recipes.stream().filter(Entry::available).toList());
        }
        List<Entry> cleaning=new ArrayList<>();
        for(boolean deep:new boolean[]{false,true}){
            String input=deep?"raw_deep_sediment":"raw_sediment";
            List<ItemStack> inputs=List.of(stack("pokelab:"+input,1));
            int fragment=0,biomaterial=0,fossil=0;
            for(int roll=0;roll<1000;roll++)switch(CleaningRules.choose(deep,roll)){
                case FRAGMENT -> fragment++;
                case BIOMATERIAL -> biomaterial++;
                case FOSSIL -> fossil++;
            }
            var fossils=CleaningRules.FOSSILS.stream().map(n->stack("cobblemon:"+n,1)).filter(io.github.selii0z.pokelab.paleontology.FossilReport::accepts).toList();
            // The native cleaner falls back to a fragment when no supported fossil exists.
            if(fossils.isEmpty())fragment+=fossil;
            addCleaning(cleaning,input+"_fragment",inputs,stack("pokelab:ancient_fragment",1),fragment/10.0);
            addCleaning(cleaning,input+"_biomaterial",inputs,stack("pokelab:preserved_biomaterial",1),biomaterial/10.0);
            for(int i=0;i<fossils.size();i++)addCleaning(cleaning,input+"_fossil_"+i,inputs,fossils.get(i),fossil/(10.0*fossils.size()));
        }
        registration.addRecipes(TYPES.get(4),cleaning.stream().filter(Entry::available).toList());
        List<Entry> exceptional=new ArrayList<>();
        for(var r:ExceptionalRecipeGuide.PREVIEW){
            var inputs=r.ingredients().stream().map(s->stack(s.item(),s.count())).toList();
            exceptional.add(new Entry(r.id(),Component.translatable("pokelab.jei.exceptional"),inputs,stack(r.output(),1),r.durationTicks(),r.totalEnergy(),Component.translatable("pokelab.jei.exceptional_note")));
        }
        registration.addRecipes(TYPES.get(5),exceptional.stream().filter(Entry::available).toList());
        for(String resource:List.of("raw_sediment","raw_deep_sediment","raw_chromatic_essence")){
            var item=stack("pokelab:"+resource,1);
            if(!item.isEmpty()){
                Component[] info=new Component[5];
                for(int i=0;i<info.length;i++)info[i]=Component.translatable("pokelab.resource."+resource+"."+i);
                registration.addIngredientInfo(item,VanillaTypes.ITEM_STACK,info);
            }
        }
    }
    private static void addCleaning(List<Entry> recipes,String id,List<ItemStack> input,ItemStack output,double chance){
        recipes.add(new Entry(id,Component.translatable("pokelab.jei.cleaning"),input,output,CleaningRules.TICKS,(long)CleaningRules.TICKS*CleaningRules.COST,
            Component.translatable("pokelab.jei.chance",String.format(java.util.Locale.ROOT,"%.2f",chance))));
    }
    @Override public void onRuntimeAvailable(IJeiRuntime runtime){
        RecipeLinks.install(stack->{
            var focus=runtime.getJeiHelpers().getFocusFactory().createFocus(RecipeIngredientRole.OUTPUT,VanillaTypes.ITEM_STACK,stack);
            runtime.getRecipesGui().show(List.of(focus));
            return true;
        });
    }
    @Override public void onRuntimeUnavailable(){RecipeLinks.reset();}
    private static final class Category implements IRecipeCategory<Entry>{
        private final RecipeType<Entry> type;
        private final String machine;
        private final IDrawable background,icon,slot;
        Category(IGuiHelper gui,RecipeType<Entry> type,String machine){
            this.type=type;this.machine=machine;background=gui.createBlankDrawable(164,90);
            icon=gui.createDrawableItemStack(stack("pokelab:"+machine,1));slot=gui.getSlotDrawable();
        }
        @Override public RecipeType<Entry> getRecipeType(){return type;}
        @Override public Component getTitle(){return Component.translatable("block.pokelab."+machine);}
        @Override public IDrawable getBackground(){return background;}
        @Override public IDrawable getIcon(){return icon;}
        @Override public ResourceLocation getRegistryName(Entry r){return id("jei/"+r.id());}
        @Override public void setRecipe(IRecipeLayoutBuilder builder,Entry recipe,IFocusGroup focuses){
            for(int i=0;i<recipe.inputs().size();i++)builder.addSlot(RecipeIngredientRole.INPUT,5+(i%3)*20,20+(i/3)*20)
                .setBackground(slot,-1,-1).addItemStack(recipe.inputs().get(i));
            builder.addSlot(RecipeIngredientRole.OUTPUT,134,30).setBackground(slot,-1,-1).addItemStack(recipe.output());
        }
        @Override public void draw(Entry recipe,IRecipeSlotsView slots,GuiGraphics g,double mx,double my){
            var font=Minecraft.getInstance().font;
            LabUi.housing(g,0,0,164,90,UiStyle.RESEARCH.accent,15);
            LabUi.fitted(g,font,recipe.label(),82,4,150,UiStyle.TEXT,1f);
            LabUi.text(g,font,Component.literal("→"),94,33,22,UiStyle.ENERGY);
            LabUi.fitted(g,font,Component.literal((recipe.ticks()/20)+" s  ·  "+LabUi.amount(recipe.energy())+" FE"),82,66,154,UiStyle.ENERGY,.9f);
            LabUi.fitted(g,font,recipe.note(),82,78,154,UiStyle.MUTED,.85f);
        }
    }
}
