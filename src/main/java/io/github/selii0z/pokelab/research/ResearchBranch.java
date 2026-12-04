package io.github.selii0z.pokelab.research;
import java.util.List;
import static io.github.selii0z.pokelab.research.Technology.*;

/** Views over the existing technology graph. Repeated nodes are shared prerequisites, not new purchases. */
public enum ResearchBranch {
    INCUBATION(FOUNDATIONS,Technology.INCUBATION,EMBRYO_SCAN,INCUBATOR_II,INCUBATOR_III),
    GENETICS(EMBRYO_SCAN,Technology.GENETICS,GENETIC_OPTIMIZATION),
    ECOLOGY(FIELD_SCANNER,Technology.ECOLOGY,RADAR_I,RADAR_II,RADAR_III),
    CHROMATOLOGY(GENETIC_OPTIMIZATION,Technology.CHROMATOLOGY,EXCEPTIONAL_CRYSTALLIZATION),
    PALEONTOLOGY(Technology.BIOLOGY,Technology.PALEONTOLOGY),
    BIOLOGY(FIELD_SCANNER,Technology.BIOLOGY),
    BIOCHEMISTRY(FOUNDATIONS,Technology.BIOCHEMISTRY),
    ENGINEERING(FOUNDATIONS,Technology.ENGINEERING);
    public final List<Technology> nodes;
    ResearchBranch(Technology... nodes){this.nodes=List.of(nodes);}
    public static ResearchBranch at(int index){return values()[Math.max(0,Math.min(values().length-1,index))];}
    public boolean contains(Technology tech){return nodes.contains(tech);}
}
