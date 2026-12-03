package io.github.selii0z.pokelab.paleontology;
public final class FossilRules {
    public static final int SLOTS=2,TICKS=100,COST=20,CAPACITY=20000,REWARD=100,MAX_RECORDS=4096,TEXT=96;
    private FossilRules(){}
    public static int advance(int progress,boolean paid){return Math.min(TICKS,Math.max(0,Math.min(TICKS,progress))+(paid?1:0));}
    public static boolean validId(String id){return id!=null&&!id.isBlank()&&id.length()<=TEXT&&id.matches("[a-z0-9_.-]+:[a-z0-9_./-]+");}
    public static boolean record(java.util.Set<String> records,String id){return records.size()<MAX_RECORDS&&validId(id)&&records.add(id);}
}
