package io.github.selii0z.pokelab.client;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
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
    void draw(GuiGraphics g,Font font,int x,int y,int accent){
        hover.clear();
        LabUi.text(g,font,Component.translatable("pokelab.ui.recipe_book"),x+8,y,116,UiStyle.TEXT);
        for(int i=0;i<recipes.length;i++){
            Recipe r=recipes[i];int sy=y+13+i*51;
            g.fill(x+5,sy,x+130,sy+48,0xff101f29);
            g.fill(x+5,sy,x+7,sy+48,accent);
            LabUi.text(g,font,Component.translatable(r.label),x+10,sy+4,116,accent);
            for(int j=0;j<r.inputs.length;j++)drawIcon(g,font,r.inputs[j],x+10+j*22,sy+16);
            g.fill(x+78,sy+23,x+91,sy+25,accent);g.fill(x+88,sy+21,x+90,sy+23,accent);g.fill(x+88,sy+25,x+90,sy+27,accent);
            drawIcon(g,font,r.output,x+104,sy+16);
            LabUi.text(g,font,Component.literal((r.ticks/20)+" s  /  "+(r.ticks*r.cost)+" FE"),x+10,sy+35,116,UiStyle.MUTED);
        }
    }
    private void drawIcon(GuiGraphics g,Font font,Ingredient item,int x,int y){
        ItemStack stack=item.stack();if(stack.isEmpty())return;
        g.fill(x-1,y-1,x+17,y+17,0xff344b56);
        g.fill(x,y,x+16,y+16,0xff0a161f);
        g.renderItem(stack,x,y);g.renderItemDecorations(font,stack,x,y);
        hover.add(new Icon(stack,x,y));
    }
    void tooltip(GuiGraphics g,Font font,int mx,int my){
        for(Icon icon:hover)if(mx>=icon.x&&mx<icon.x+16&&my>=icon.y&&my<icon.y+16){g.renderTooltip(font,icon.stack,mx,my);return;}
    }
}
