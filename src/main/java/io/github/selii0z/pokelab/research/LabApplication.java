package io.github.selii0z.pokelab.research;
/** Server-authoritative destinations. Branch links expose research, not remote machines. */
public enum LabApplication {
    RESEARCH(1,ResearchBranch.INCUBATION,null,0x59c9d8),
    OBSERVATIONS(0,null,null,0x79d8bc),
    MISSIONS(2,null,null,0xe295b8),
    GENETICS(1,ResearchBranch.GENETICS,null,0x65c4ac),
    SHINY(7,null,Technology.CHROMATOLOGY,0xba92ea),
    FOSSILS(5,null,Technology.PALEONTOLOGY,0xd5af76),
    ECOLOGY(1,ResearchBranch.ECOLOGY,null,0x7cbe75),
    ENGINEERING(1,ResearchBranch.ENGINEERING,null,0xe5c46e),
    BIOCHEMISTRY(1,ResearchBranch.BIOCHEMISTRY,null,0xe295b8),
    BIOLOGY(1,ResearchBranch.BIOLOGY,null,0x59c9d8),
    INCUBATION(1,ResearchBranch.INCUBATION,null,0x8fa9dc),
    CHROMATOLOGY(1,ResearchBranch.CHROMATOLOGY,null,0xba92ea);
    public static final int HOME_TAB=10,HOME_BUTTON=13,FIRST=40,LAST=51;
    public final int tab,color;
    public final ResearchBranch branch;
    public final Technology required;
    LabApplication(int tab,ResearchBranch branch,Technology required,int color){this.tab=tab;this.branch=branch;this.required=required;this.color=0xff000000|color;}
    public int button(){return FIRST+ordinal();}
    public int page(){return branch==null?0:branch.ordinal();}
    public boolean available(int mask){return required==null||JournalRules.known(mask,required);}
    public static LabApplication fromButton(int id){return id>=FIRST&&id<=LAST?values()[id-FIRST]:null;}
}
