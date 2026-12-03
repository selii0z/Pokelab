import io.github.selii0z.pokelab.incubation.EmbryoReport;
public class EmbryoTest {
    static int checks;
    static void check(boolean b){checks++;if(!b)throw new AssertionError("Check "+checks);}
    public static void main(String[] args){
        check(EmbryoReport.seconds(0)==0);check(EmbryoReport.seconds(1)==1);
        check(EmbryoReport.seconds(20)==1);check(EmbryoReport.seconds(21)==2);
        check(EmbryoReport.seconds(-1)==0);check(EmbryoReport.seconds(Integer.MAX_VALUE)==107374183L);
        check(EmbryoReport.STORAGE_SLOTS==18);check(EmbryoReport.validSlot(0));check(EmbryoReport.validSlot(17));
        check(!EmbryoReport.validSlot(-1));check(!EmbryoReport.validSlot(18));
        System.out.println("PASS: "+checks+" checks (embryo report)");
    }
}
