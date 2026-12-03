package io.github.selii0z.pokelab.research;
public enum ResourceEntry {
    RAW_SEDIMENT("raw_sediment",2),
    RAW_DEEP_SEDIMENT("raw_deep_sediment",2),
    ANCIENT_FRAGMENT("ancient_fragment",2),
    PRESERVED_BIOMATERIAL("preserved_biomaterial",2),
    PURIFIED_BIOMATERIAL("purified_biomaterial",3),
    DNA_CONCENTRATE("dna_concentrate",4),
    GENETIC_REAGENT("genetic_reagent",4),
    RAW_CHROMATIC_ESSENCE("raw_chromatic_essence",-1),
    PURIFIED_CHROMATIC_ESSENCE("purified_chromatic_essence",6),
    CHROMATIC_CRYSTAL("chromatic_crystal",6),
    CHROMATIC_REAGENT("chromatic_reagent",6),
    THERMAL_CATALYST("thermal_catalyst",0);
    public static final int TAB=15,OPEN=116,PREVIOUS=117,NEXT=118,LINK=119,CALCULATOR=120;
    public final String id;
    private final int wiki;
    ResourceEntry(String id,int wiki){this.id=id;this.wiki=wiki;}
    public WikiEntry linked(){return WikiEntry.at(wiki);}
    public static ResourceEntry at(int index){return values()[Math.max(0,Math.min(values().length-1,index))];}
}
