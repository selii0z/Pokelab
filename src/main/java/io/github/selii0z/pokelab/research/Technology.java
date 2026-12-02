package io.github.selii0z.pokelab.research;
import java.util.List;
public enum Technology {
    FOUNDATIONS(0,0), FIELD_SCANNER(25,25,FOUNDATIONS),
    INCUBATION(100,100,FOUNDATIONS), EMBRYO_SCAN(180,250,INCUBATION),
    ECOLOGY(100,100,FIELD_SCANNER), RADAR_I(200,350,ECOLOGY),
    RADAR_II(600,1500,RADAR_I), RADAR_III(1800,6000,RADAR_II),
    GENETICS(250,500,EMBRYO_SCAN), GENETIC_OPTIMIZATION(1500,5000,GENETICS),
    CHROMATOLOGY(3000,12000,GENETIC_OPTIMIZATION),
    BIOLOGY(100,100,FIELD_SCANNER), PALEONTOLOGY(250,500,BIOLOGY),
    BIOCHEMISTRY(200,350,FOUNDATIONS), ENGINEERING(150,200,FOUNDATIONS),
    INCUBATOR_II(350,800,INCUBATION,ENGINEERING),
    INCUBATOR_III(1200,3500,INCUBATOR_II,BIOCHEMISTRY);
    public final long cost, minXp;
    public final List<Technology> prerequisites;
    Technology(long cost,long minXp,Technology... prerequisites) {
        this.cost=cost; this.minXp=minXp; this.prerequisites=List.of(prerequisites);
    }
}
