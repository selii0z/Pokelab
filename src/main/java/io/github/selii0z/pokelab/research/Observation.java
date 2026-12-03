package io.github.selii0z.pokelab.research;
/** Historical scans counted since journal installation, not reconstructed from old discoveries. */
public record Observation(int count,int minimum,int maximum,long first,long last) {
    public static final int MAX_COUNT=1_000_000_000;
    public static Observation unknown(){return new Observation(0,0,0,0,0);}
    public static Observation restore(int count,int min,int max,long first,long last){
        if(count<=0||min<1||max<min||max>100||first<0||last<first)return unknown();
        return new Observation(Math.min(count,MAX_COUNT),min,max,first,last);
    }
    public Observation record(int level,long tick){
        if(level<1||level>100||tick<0)return this;
        if(count==0)return new Observation(1,level,level,tick,tick);
        return new Observation(Math.min(MAX_COUNT,count+1),Math.min(minimum,level),Math.max(maximum,level),Math.min(first,tick),Math.max(last,tick));
    }
}
