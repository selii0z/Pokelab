package io.github.selii0z.pokelab.research;
import java.util.*;
/** Reference recipes bundled in Pokelab 0.9.6; datapacks may replace them. */
public enum WikiEntry {
    SYNTHESIZER("thermal_synthesizer",null,null,"IGICBCIRI","I=minecraft:iron_ingot;G=minecraft:glass;C=pokelab:scientific_circuit;B=minecraft:blaze_rod;R=minecraft:redstone"),
    GENERATOR("thermal_generator",null,null,"ICICFCIRI","I=minecraft:iron_ingot;C=minecraft:copper_ingot;F=minecraft:furnace;R=pokelab:scientific_circuit"),
    CLEANER("sediment_cleaner",Technology.PALEONTOLOGY,null,"ICIGBGIRI","I=minecraft:iron_ingot;C=pokelab:scientific_circuit;G=minecraft:glass;B=minecraft:bucket;R=minecraft:copper_block"),
    PURIFIER("biomaterial_purifier",Technology.BIOCHEMISTRY,null,"ICIGAGIRI","I=minecraft:iron_ingot;C=pokelab:scientific_circuit;G=minecraft:glass;A=minecraft:amethyst_block;R=minecraft:redstone_block"),
    EXTRACTOR("dna_extractor",Technology.GENETICS,Technology.BIOCHEMISTRY,"ICIGBGIRI","I=minecraft:iron_ingot;C=pokelab:scientific_circuit;G=minecraft:glass;B=pokelab:biomaterial_purifier;R=minecraft:amethyst_block"),
    GENETIC_STATION("genetic_station",Technology.GENETICS,null,"ICIGTGIRI","I=minecraft:iron_ingot;C=pokelab:scientific_circuit;G=minecraft:glass;T=pokelab:research_terminal;R=minecraft:amethyst_block"),
    CRYSTALLIZER("chromatic_crystallizer",Technology.CHROMATOLOGY,Technology.BIOCHEMISTRY,"ICIGBGIRI","I=minecraft:iron_ingot;C=pokelab:scientific_circuit;G=minecraft:tinted_glass;B=pokelab:dna_extractor;R=minecraft:amethyst_block"),
    CONTROLLER("lab_controller",Technology.ENGINEERING,null,"ICIGTGIRI","I=minecraft:iron_ingot;C=pokelab:scientific_circuit;G=minecraft:glass;T=pokelab:research_terminal;R=minecraft:redstone_block"),
    EXCEPTIONAL_CHAMBER("exceptional_chamber",Technology.EXCEPTIONAL_CRYSTALLIZATION,null,"NGNCBCADA","N=minecraft:netherite_block;G=minecraft:tinted_glass;C=pokelab:scientific_circuit;B=pokelab:chromatic_crystallizer;A=minecraft:amethyst_block;D=minecraft:diamond_block");
    public static final int TAB=13,OPEN=18,SELECT=100,LINK=108;
    public final String id;
    public final Technology first,second;
    private final String pattern;
    private final Map<Character,String> key;
    WikiEntry(String id,Technology first,Technology second,String pattern,String keys){
        this.id=id;this.first=first;this.second=second;this.pattern=pattern;
        var map=new HashMap<Character,String>();for(String pair:keys.split(";"))map.put(pair.charAt(0),pair.substring(2));key=Map.copyOf(map);
        if(pattern.length()!=9||pattern.chars().anyMatch(c->!key.containsKey((char)c)))throw new IllegalArgumentException(id);
    }
    public String ingredient(int slot){return slot<0||slot>=9?"":key.get(pattern.charAt(slot));}
    public boolean available(int mask){return (first==null||JournalRules.known(mask,first))&&(second==null||JournalRules.known(mask,second));}
    public WikiEntry linked(){return switch(this){case EXTRACTOR->PURIFIER;case CRYSTALLIZER->EXTRACTOR;case EXCEPTIONAL_CHAMBER->CRYSTALLIZER;default->null;};}
    public int button(){return this==EXCEPTIONAL_CHAMBER?19:SELECT+ordinal();}
    public static WikiEntry fromButton(int id){return id==19?EXCEPTIONAL_CHAMBER:id>=SELECT&&id<LINK?at(id-SELECT):null;}
    public static WikiEntry at(int i){return i>=0&&i<values().length?values()[i]:null;}
}
