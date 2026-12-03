package io.github.selii0z.pokelab.research;
import java.util.*;
/** Observed forms and chromatic flags, not a count of individual Pokemon. */
public final class VariantLog {
    public static final String STANDARD="@standard";
    public static final int LIMIT=64,NORMAL=1,SHINY=2;
    private final Map<String,Integer> forms=new TreeMap<>();
    private static boolean valid(String form){return form!=null&&!form.isBlank()&&form.length()<=64&&form.chars().noneMatch(Character::isISOControl);}
    public boolean record(String form,boolean shiny){return merge(form,shiny?SHINY:NORMAL);}
    public boolean merge(String form,int flags){
        if(!valid(form)||(flags&3)==0||(!forms.containsKey(form)&&forms.size()>=LIMIT))return false;
        int old=flags(form),next=old|(flags&3);
        if(next==old)return false;
        forms.put(form,next);return true;
    }
    public int flags(String form){return forms.getOrDefault(form,0);}
    public List<String> forms(){
        List<String> result=new ArrayList<>();result.add(STANDARD);
        for(String form:forms.keySet())if(!form.equals(STANDARD))result.add(form);
        return List.copyOf(result);
    }
    public Map<String,Integer> entries(){return Map.copyOf(forms);}
}
