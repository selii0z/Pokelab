package fr.pokelab.docs;
/** Normalized source centre, zoom, and centred output rectangle. */
public record Crop(float x,float y,float zoom,float areaW,float areaH){
 public Crop(float x,float y,float zoom){this(x,y,zoom,1,1);}
 public static final Crop NONE=new Crop(.5f,.5f,0f);
 public static final Crop CENTER=new Crop(.5f,.5f,1f);
 public static final float MAX_ZOOM=10f,MIN_AREA=.15f;
 public static float ratio(int span){return span==2?30f/20f:14f/25.5f;}
 private static boolean unit(float f){return Float.isFinite(f)&&f>=MIN_AREA&&f<=1;}
 public boolean valid(){return Float.isFinite(x)&&Float.isFinite(y)&&Float.isFinite(zoom)&&x>=0&&x<=1&&y>=0&&y<=1&&(zoom==0||(zoom>=1&&zoom<=MAX_ZOOM))&&unit(areaW)&&unit(areaH);}
 public boolean enabled(){return zoom>=1;}
 private float effective(float ratio){return ratio*areaW/areaH;}
 public float width(float ratio,float source){return Math.min(1f,effective(ratio)/source)/Math.max(1f,zoom);}
 public float height(float ratio,float source){return Math.min(1f,source/effective(ratio))/Math.max(1f,zoom);}
 public Crop clamp(float ratio,float source){if(!Float.isFinite(x)||!Float.isFinite(y)||!Float.isFinite(zoom)||!enabled()||!unit(areaW)||!unit(areaH))return NONE;float w=width(ratio,source)/2,h=height(ratio,source)/2;return new Crop(Math.max(w,Math.min(1-w,x)),Math.max(h,Math.min(1-h,y)),zoom,areaW,areaH);}
 public float u0(float ratio,float source){return clamp(ratio,source).x()-width(ratio,source)/2;}
 public float v0(float ratio,float source){return clamp(ratio,source).y()-height(ratio,source)/2;}
}