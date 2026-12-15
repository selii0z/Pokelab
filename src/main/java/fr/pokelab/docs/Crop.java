package fr.pokelab.docs;
/** Normalized source centre, zoom relative to the minimum full-coverage crop. */
public record Crop(float x,float y,float zoom){
 public static final Crop NONE=new Crop(.5f,.5f,0f);
 public static final Crop CENTER=new Crop(.5f,.5f,1f);
 public static final float MAX_ZOOM=10f;
 public static float ratio(int span){return span==2?30f/20f:14f/25.5f;}
 public boolean valid(){return Float.isFinite(x)&&Float.isFinite(y)&&Float.isFinite(zoom)&&x>=0&&x<=1&&y>=0&&y<=1&&(zoom==0||(zoom>=1&&zoom<=MAX_ZOOM));}
 public boolean enabled(){return zoom>=1;}
 public float width(float ratio){return Math.min(1f,ratio/1.5f)/Math.max(1f,zoom);}
 public float height(float ratio){return Math.min(1f,1.5f/ratio)/Math.max(1f,zoom);}
 public Crop clamp(float ratio){if(!valid()||!enabled())return NONE;float w=width(ratio)/2,h=height(ratio)/2;return new Crop(Math.max(w,Math.min(1-w,x)),Math.max(h,Math.min(1-h,y)),zoom);}
 public float u0(float ratio){return clamp(ratio).x()-width(ratio)/2;}
 public float v0(float ratio){return clamp(ratio).y()-height(ratio)/2;}
}
