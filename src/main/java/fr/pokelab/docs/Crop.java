package fr.pokelab.docs;
/** Source centre/zoom and independently sized and positioned output region. */
public record Crop(float x,float y,float zoom,float areaW,float areaH,float outX,float outY,boolean stretch,float sourceW,float sourceH){
 public Crop(float x,float y,float zoom,float areaW,float areaH,float outX,float outY,boolean stretch){this(x,y,zoom,areaW,areaH,outX,outY,stretch,0,0);}
 public Crop(float x,float y,float zoom){this(x,y,zoom,1,1,.5f,.5f,false);}
 public Crop(float x,float y,float zoom,float w,float h){this(x,y,zoom,w,h,.5f,.5f,false);}
 public static final Crop NONE=new Crop(.5f,.5f,0f);
 public static final Crop CENTER=new Crop(.5f,.5f,1f);
 public static final float MAX_ZOOM=10f,MIN_AREA=.15f;
 public static float ratio(int span){return switch(span){case 1->14f/25.5f;case 2,3->1.5f;case 5->2f;default->1f;};}
 private static boolean unit(float f){return Float.isFinite(f)&&f>=MIN_AREA&&f<=1;}
 private static boolean pos(float f){return Float.isFinite(f)&&f>=0&&f<=1;}
 public boolean explicit(){return sourceW>0&&sourceH>0;}
 private static boolean bounded(float f){return Float.isFinite(f)&&Math.abs(f)<=100000;}
 public boolean valid(){return (explicit()?bounded(x)&&bounded(y)&&bounded(sourceW)&&bounded(sourceH):sourceW==0&&sourceH==0&&pos(x)&&pos(y))&&pos(outX)&&pos(outY)&&Float.isFinite(zoom)&&(zoom==0||(zoom>=1&&zoom<=MAX_ZOOM))&&unit(areaW)&&unit(areaH);}
 public boolean enabled(){return zoom>=1;}
 private float effective(float ratio){return ratio*areaW/areaH;}
 public float width(float ratio,float source){return explicit()?sourceW:(stretch?1f:Math.min(1f,effective(ratio)/source))/Math.max(1f,zoom);}
 public float height(float ratio,float source){return explicit()?sourceH:(stretch?1f:Math.min(1f,source/effective(ratio)))/Math.max(1f,zoom);}
 public float left(){return outX*(1-areaW);}
 public float top(){return outY*(1-areaH);}
 public Crop clamp(float ratio,float source){if(explicit())return valid()?this:NONE;if(!Float.isFinite(x)||!Float.isFinite(y)||!Float.isFinite(zoom)||!enabled()||!unit(areaW)||!unit(areaH)||!pos(outX)||!pos(outY))return NONE;float w=width(ratio,source)/2,h=height(ratio,source)/2;return new Crop(Math.max(w,Math.min(1-w,x)),Math.max(h,Math.min(1-h,y)),Math.max(1,Math.min(MAX_ZOOM,zoom)),areaW,areaH,outX,outY,stretch);}
 public Crop source(float nx,float ny,float z){return new Crop(nx,ny,z,areaW,areaH,outX,outY,stretch,sourceW,sourceH);}
 public Crop region(float w,float h,float px,float py,boolean str){return new Crop(x,y,zoom,w,h,px,py,str);}
 public float u0(float ratio,float source){return clamp(ratio,source).x()-width(ratio,source)/2;}
 public float v0(float ratio,float source){return clamp(ratio,source).y()-height(ratio,source)/2;}
}