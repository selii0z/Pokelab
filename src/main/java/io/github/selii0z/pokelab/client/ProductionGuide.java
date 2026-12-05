package io.github.selii0z.pokelab.client;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import io.github.selii0z.pokelab.machine.ProcessingCycle;
import io.github.selii0z.pokelab.biochemistry.PurificationRules;
import io.github.selii0z.pokelab.genetics.ExtractionRules;
import io.github.selii0z.pokelab.chromatology.CrystallizationRules;
import java.util.ArrayList;
import java.util.List;

/** Read-only recipe diagrams. Never inserted into a menu or sent to the server. */
final class ProductionGuide {
    record Ingredient(String id,int count){
        ItemStack stack(){var idKey=ResourceLocation.tryParse(id);return idKey==null?ItemStack.EMPTY:new ItemStack(BuiltInRegistries.ITEM.get(idKey),count);}
    }
    record Recipe(String label,int ticks,int cost,Ingredient[] inputs,Ingredient output){}
    static Ingredient ingredient(String id,int n){return new Ingredient(id,n);}
    static Recipe recipe(String label,int ticks,int cost,Ingredient output,Ingredient... inputs){return new Recipe(label,ticks,cost,inputs,output);}
    private record Icon(ItemStack stack,int x,int y){}
    private final Recipe[] recipes;
    private final List<Icon> hover=new ArrayList<>();
    ProductionGuide(Recipe... recipes){this.recipes=recipes;}
    static ProductionGuide thermal(){return new ProductionGuide(ProductionGuide.recipe("pokelab.ui.thermal_recipe",ProcessingCycle.DURATION,20,
        ProductionGuide.ingredient("pokelab:thermal_catalyst",1),ProductionGuide.ingredient("pokelab:sample_vial",1),
        ProductionGuide.ingredient("minecraft:blaze_powder",1),ProductionGuide.ingredient("minecraft:redstone",1)));}
    static ProductionGuide purification(){return new ProductionGuide(ProductionGuide.recipe("pokelab.ui.purification",PurificationRules.TICKS,PurificationRules.COST,ProductionGuide.ingredient("pokelab:purified_biomaterial",1),ProductionGuide.ingredient("pokelab:preserved_biomaterial",1),ProductionGuide.ingredient("pokelab:ancient_fragment",4),ProductionGuide.ingredient("pokelab:thermal_catalyst",1)));}
    static ProductionGuide extraction(){return new ProductionGuide(ProductionGuide.recipe("pokelab.extractor.extract",ExtractionRules.Recipe.EXTRACT.ticks,ExtractionRules.Recipe.EXTRACT.cost,ProductionGuide.ingredient("pokelab:dna_concentrate",1),ProductionGuide.ingredient("pokelab:purified_biomaterial",2),ProductionGuide.ingredient("pokelab:sample_vial",1),ProductionGuide.ingredient("minecraft:echo_shard",1)),
        ProductionGuide.recipe("pokelab.extractor.stabilize",ExtractionRules.Recipe.STABILIZE.ticks,ExtractionRules.Recipe.STABILIZE.cost,ProductionGuide.ingredient("pokelab:genetic_reagent",1),ProductionGuide.ingredient("pokelab:dna_concentrate",1),ProductionGuide.ingredient("pokelab:sample_vial",1),ProductionGuide.ingredient("pokelab:thermal_catalyst",1)));}
    static ProductionGuide crystallization(){return new ProductionGuide(ProductionGuide.recipe("pokelab.crystallizer.purify",CrystallizationRules.Recipe.PURIFY.ticks,CrystallizationRules.Recipe.PURIFY.cost,ProductionGuide.ingredient("pokelab:purified_chromatic_essence",1),ProductionGuide.ingredient("pokelab:raw_chromatic_essence",1),ProductionGuide.ingredient("pokelab:sample_vial",1),ProductionGuide.ingredient("minecraft:amethyst_shard",1)),
        ProductionGuide.recipe("pokelab.crystallizer.crystallize",CrystallizationRules.Recipe.CRYSTALLIZE.ticks,CrystallizationRules.Recipe.CRYSTALLIZE.cost,ProductionGuide.ingredient("pokelab:chromatic_crystal",1),ProductionGuide.ingredient("pokelab:purified_chromatic_essence",2),ProductionGuide.ingredient("pokelab:sample_vial",1),ProductionGuide.ingredient("minecraft:echo_shard",1)),
        ProductionGuide.recipe("pokelab.crystallizer.stabilize",CrystallizationRules.Recipe.STABILIZE.ticks,CrystallizationRules.Recipe.STABILIZE.cost,ProductionGuide.ingredient("pokelab:chromatic_reagent",1),ProductionGuide.ingredient("pokelab:chromatic_crystal",1),ProductionGuide.ingredient("pokelab:sample_vial",1),ProductionGuide.ingredient("pokelab:genetic_reagent",1)));}
    List<Recipe> recipes(){return List.of(recipes);}
    boolean click(double mx,double my){
        for(Icon icon:hover)if(mx>=icon.x&&mx<icon.x+16&&my>=icon.y&&my<icon.y+16)return RecipeLinks.open(icon.stack);
        return false;
    }
    void draw(GuiGraphics g,Font font,int x,int y,int accent){
        hover.clear();
        LabUi.section(g,font,x+5,y,125,Component.translatable("pokelab.ui.recipe_book"),7,accent);
        for(int i=0;i<recipes.length;i++){
            Recipe r=recipes[i];int sy=y+17+i*51;
            LabUi.surface(g,x+5,sy,125,48,0xff46616e,0xff203643,UiStyle.BODY);
            g.fill(x+7,sy+2,x+18,sy+3,accent);
            LabUi.fitted(g,font,Component.translatable(r.label),x+67,sy+4,115,accent,.9f);
            for(int j=0;j<r.inputs.length;j++)drawIcon(g,font,r.inputs[j],x+10+j*22,sy+16);
            g.fill(x+78,sy+23,x+91,sy+24,accent);for(int j=0;j<4;j++){g.fill(x+88+j,sy+20+j,x+89+j,sy+21+j,accent);g.fill(x+88+j,sy+26-j,x+89+j,sy+27-j,accent);}
            drawIcon(g,font,r.output,x+104,sy+16);
            LabUi.text(g,font,Component.literal((r.ticks/20)+" s  ·  "+String.format(java.util.Locale.ROOT,"%,d",r.ticks*r.cost).replace(',', ' ')+" FE"),x+10,sy+35,116,UiStyle.MUTED);
        }
    }
    private void drawIcon(GuiGraphics g,Font font,Ingredient item,int x,int y){
        ItemStack stack=item.stack();if(stack.isEmpty())return;
        LabUi.socket(g,x,y,0xff314955);
        g.renderItem(stack,x,y);g.renderItemDecorations(font,stack,x,y);
        hover.add(new Icon(stack,x,y));
    }
    void tooltip(GuiGraphics g,Font font,int mx,int my){
        for(Icon icon:hover)if(mx>=icon.x&&mx<icon.x+16&&my>=icon.y&&my<icon.y+16){g.renderTooltip(font,icon.stack,mx,my);return;}
    }
}
