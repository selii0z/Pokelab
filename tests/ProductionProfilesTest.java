import io.github.selii0z.pokelab.energy.ProductionProfiles;
public class ProductionProfilesTest {
 static int n;
 static void check(boolean b){n++;if(!b)throw new AssertionError("Check "+n);}
 public static void main(String[] args){
  check(ProductionProfiles.mask(0,31)==0);check(ProductionProfiles.mask(1,0)==24);check(ProductionProfiles.mask(2,0)==31);
  check(ProductionProfiles.mask(3,10)==10);check(ProductionProfiles.mask(4,-1)==31);check(!ProductionProfiles.custom(2)&&ProductionProfiles.custom(3)&&!ProductionProfiles.custom(5));
  for(int i=0;i<5;i++){check(ProductionProfiles.held(31,i));check(!ProductionProfiles.held(0,i));check(ProductionProfiles.toggle(0,i)==1<<i);check(ProductionProfiles.toggle(1<<i,i)==0);}
  check(ProductionProfiles.held(24,3)&&ProductionProfiles.held(24,4)&&!ProductionProfiles.held(24,2));
  check(!ProductionProfiles.held(31,-1)&&!ProductionProfiles.held(31,5));check(ProductionProfiles.toggle(7,5)==7);
  System.out.println("PASS: "+n+" checks (production profile masks)");
 }
}
