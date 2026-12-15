package fr.pokelab.docs;
/** Shared normalized screen geometry and texture coordinates. */
public record DisplayProjection(float left,float top,float right,float bottom,float u0,float v0,float u1,float v1){
 public static DisplayProjection of(float screen,float source,boolean fill,Crop crop){
  if(fill){
   Crop c=(crop.enabled()?crop:Crop.CENTER).clamp(screen,source);
   float u=c.u0(screen,source),v=c.v0(screen,source);
   float sw=c.width(screen,source),sh=c.height(screen,source);
   float u0=Math.max(0,u),v0=Math.max(0,v),u1=Math.min(1,u+sw),v1=Math.min(1,v+sh);
   if(u1<=u0||v1<=v0)return new DisplayProjection(0,0,0,0,0,0,0,0);
   return new DisplayProjection(c.left()+c.areaW()*(u0-u)/sw,c.top()+c.areaH()*(v0-v)/sh,c.left()+c.areaW()*(u1-u)/sw,c.top()+c.areaH()*(v1-v)/sh,u0,v0,u1,v1);
  }
  float w=Math.min(1,source/screen),h=Math.min(1,screen/source);
  return new DisplayProjection((1-w)/2,(1-h)/2,(1+w)/2,(1+h)/2,0,0,1,1);
 }
}