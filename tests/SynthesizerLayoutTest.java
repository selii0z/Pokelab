import io.github.selii0z.pokelab.machine.SynthesizerLayout;
import java.util.ArrayList;
public final class SynthesizerLayoutTest {
    record Rect(int x,int y,int w,int h) {
        boolean overlaps(Rect b){return x<b.x+b.w&&b.x<x+w&&y<b.y+b.h&&b.y<y+h;}
    }
    static void check(boolean ok){if(!ok)throw new AssertionError();}
    public static void main(String[] args){
        var slots=new ArrayList<Rect>();
        for(int i=0;i<9;i++)slots.add(new Rect(SynthesizerLayout.machineX(i)-1,SynthesizerLayout.machineY(i)-1,18,18));
        for(int i=0;i<36;i++)slots.add(new Rect(SynthesizerLayout.playerX(i)-1,SynthesizerLayout.playerY(i)-1,18,18));
        for(int i=0;i<slots.size();i++){
            var r=slots.get(i);check(r.x>=8&&r.x+r.w<=195&&r.y>=31&&r.y+r.h<=246);
            for(int j=0;j<i;j++)check(!r.overlaps(slots.get(j)));
            check(!r.overlaps(new Rect(201,31,127,212)));
        }
        check(SynthesizerLayout.WIDTH==336&&SynthesizerLayout.HEIGHT==250);
        System.out.println("PASS: 45 aligned, non-overlapping slots");
    }
}
