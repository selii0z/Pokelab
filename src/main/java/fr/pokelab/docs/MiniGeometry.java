package fr.pokelab.docs;
/** Shared panel dimensions and Y-X rotation, in block-local coordinates. */
final class MiniGeometry{
 static final double PIVOT=.5, HALF=6.25/16, DEPTH=.25/16, IMAGE=5.75/16;
 static int angle(int v){return Math.max(-45,Math.min(45,Math.round(v/5f)*5));}
 static double[] point(double x,double y,double z,int tilt,int swivel){
  double a=Math.toRadians(tilt),b=Math.toRadians(swivel);
  double yy=y*Math.cos(a)-z*Math.sin(a),zz=y*Math.sin(a)+z*Math.cos(a);
  return new double[]{PIVOT+x*Math.cos(b)+zz*Math.sin(b),PIVOT+yy,PIVOT-x*Math.sin(b)+zz*Math.cos(b)};
 }
}