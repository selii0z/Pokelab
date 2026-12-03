package io.github.selii0z.pokelab.energy;
import java.util.*;
/** Transient samples for one open controller session; invalid intervals break the series. */
public final class MonitorHistory {
    public static final int LIMIT=30;
    public record Sample(int production,int consumption){}
    private final ArrayDeque<Sample> samples=new ArrayDeque<>();
    public void add(int production,int consumption){
        if(production<0||consumption<0){samples.clear();return;}
        if(samples.size()==LIMIT)samples.removeFirst();
        samples.addLast(new Sample(production,consumption));
    }
    public List<Sample> samples(){return List.copyOf(samples);}
    public static int height(int rate,int scale,int pixels){
        if(rate<=0||scale<=0||pixels<=0)return 0;
        return (int)(Math.min((long)rate,scale)*pixels/scale);
    }
    public static int balance(int production,int consumption){
        return production<0||consumption<0?0:production-consumption;
    }
}
