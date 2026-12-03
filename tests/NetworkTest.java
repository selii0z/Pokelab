import java.util.*;
import io.github.selii0z.pokelab.energy.BoundedNetwork;
public class NetworkTest {
    static int checks;
    static void check(boolean b){checks++;if(!b)throw new AssertionError("Check "+checks);}
    public static void main(String[] args){
        Map<Integer,List<Integer>> graph=Map.of(1,List.of(2,3),2,List.of(1,4),3,List.of(4,1),4,List.of(2,3));
        check(BoundedNetwork.visit(List.of(1),graph::get,128).equals(List.of(1,2,3,4)));
        check(BoundedNetwork.visit(List.of(1),graph::get,2).equals(List.of(1,2)));
        check(BoundedNetwork.visit(List.of(1,1,2),graph::get,1).equals(List.of(1)));
        check(BoundedNetwork.visit(List.of(1),graph::get,0).isEmpty());
        check(BoundedNetwork.visit(List.<Integer>of(),graph::get,128).isEmpty());
        var longPath=BoundedNetwork.visit(List.of(0),i->List.of(i+1),128);
        check(longPath.size()==128&&longPath.get(127)==127);
        check(BoundedNetwork.visit(List.of(1,4),graph::get,128).size()==4);
        System.out.println("PASS: "+checks+" checks (bounded cable traversal)");
    }
}
