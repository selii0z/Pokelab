import io.github.selii0z.pokelab.ecology.RadarGuidance;
public class RadarGuidanceTest{
 public static void main(String[] args){
  long[][] dirs={{0,-1},{1,-1},{1,0},{1,1},{0,1},{-1,1},{-1,0},{-1,-1},{0,0}};
  for(int i=0;i<dirs.length;i++)if(RadarGuidance.direction(dirs[i][0],dirs[i][1])!=i)throw new AssertionError(i);
  if(RadarGuidance.zoom(8192,0)!=256||RadarGuidance.zoom(8192,128)!=512||RadarGuidance.zoom(512,384)!=512)throw new AssertionError();
 }
}