package io.github.selii0z.pokelab.client;
import com.cobblemon.mod.common.api.pokemon.PokemonSpecies;
import com.cobblemon.mod.common.item.PokemonItem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import java.util.*;

/** Display-only stack, never a Pokemon entity or an inventory item. */
final class EmbryoPreview {
    private String previous="";
    private ItemStack preview=ItemStack.EMPTY;
    void render(GuiGraphics g,String speciesId,String formId,String aspectList,String shiny,int x,int y){
        String key=speciesId+"|"+formId+"|"+aspectList+"|"+shiny;
        if(!key.equals(previous)){previous=key;preview=ItemStack.EMPTY;
            try{
                if(speciesId.isEmpty()||aspectList.equals("!"))return;
                var species=PokemonSpecies.getByIdentifier(ResourceLocation.tryParse(speciesId.contains(":")?speciesId:"cobblemon:"+speciesId));
                if(species==null)return;
                Set<String> aspects=new LinkedHashSet<>();
                if(!aspectList.isEmpty())aspects.addAll(Arrays.asList(aspectList.split(",")));
                if(!formId.isEmpty()){
                    var form=species.getFormByName(formId);
                    if(form==null)form=species.getFormByShowdownId(formId);
                    if(form==null)return;
                    aspects.addAll(form.getAspects());
                }
                if("true".equals(shiny))aspects.add("shiny");
                preview=PokemonItem.Companion.from(species,aspects.toArray(String[]::new));
            }catch(RuntimeException|LinkageError ex){preview=ItemStack.EMPTY;}
        }
        if(preview.isEmpty())return;
        g.pose().pushPose();
        try{
            g.pose().translate(x,y,0);g.pose().scale(2.5f,2.5f,1f);g.renderItem(preview,0,0);
        }catch(RuntimeException|LinkageError ex){preview=ItemStack.EMPTY;}
        finally{g.pose().popPose();}
    }
}
