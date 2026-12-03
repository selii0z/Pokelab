package io.github.selii0z.pokelab.chromatology;
import java.util.*;
/** A confirmed shiny species/form collection. One XP reward per species, never per individual. */
public final class ChromaticLog {
    public static final int TICKS=100,REWARD=200,MAX_SPECIES=4096,MAX_FORMS=64;
    public enum Result { INVALID, KNOWN, NEW_FORM, NEW_SPECIES }
    private final Map<String,Set<String>> entries=new HashMap<>();
    public static boolean validSpecies(String id){return id!=null&&id.length()<=96&&id.matches("[a-z0-9_.-]+:[a-z0-9_./-]+");}
    public static boolean validForm(String id){return id!=null&&!id.isBlank()&&id.length()<=64&&id.chars().noneMatch(Character::isISOControl);}
    public Result record(String species,String form){
        if(!validSpecies(species)||!validForm(form))return Result.INVALID;
        Set<String> forms=entries.get(species);
        if(forms==null){if(entries.size()>=MAX_SPECIES)return Result.INVALID;forms=new HashSet<>();forms.add(form);entries.put(species,forms);return Result.NEW_SPECIES;}
        if(forms.contains(form))return Result.KNOWN;
        if(forms.size()>=MAX_FORMS)return Result.INVALID;
        forms.add(form);return Result.NEW_FORM;
    }
    public boolean known(String species,String form){return entries.getOrDefault(species,Set.of()).contains(form);}
    public List<String> species(){return entries.keySet().stream().sorted().toList();}
    public List<String> forms(String species){return entries.getOrDefault(species,Set.of()).stream().sorted().toList();}
    public int formsCount(String species){return entries.getOrDefault(species,Set.of()).size();}
    public int speciesCount(){return entries.size();}
    public int formCount(){return entries.values().stream().mapToInt(Set::size).sum();}
    public Map<String,Set<String>> entries(){Map<String,Set<String>> copy=new TreeMap<>();entries.forEach((s,v)->copy.put(s,Set.copyOf(v)));return Collections.unmodifiableMap(copy);}
}
