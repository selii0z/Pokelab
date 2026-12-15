package fr.pokelab.docs;
/** Shared normalized screen geometry and texture coordinates. */
public record DisplayProjection(float left,float top,float right,float bottom,float u0,float v0,float u1,float v1){
 public static DisplayProjection of(float screen,float source,boolean fill,Crop crop){
  if(fill){
   Crop c=(crop.enabled()?crop:Crop.CENTER).clamp(screen,source);
   float u=c.u0(screen,source),v=c.v0(screen,source);
   return new DisplayProjection((1-c.areaW())/2,(1-c.areaH())/2,(1+c.areaW())/2,(1+c.areaH())/2,u,v,u+c.width(screen,source),v+c.height(screen,source));
  }
  float w=Math.min(1,source/screen),h=Math.min(1,screen/source);
  return new DisplayProjection((1-w)/2,(1-h)/2,(1+w)/2,(1+h)/2,0,0,1,1);
 }
}