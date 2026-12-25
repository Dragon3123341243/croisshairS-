package dev.dragon.crosshair;

import net.minecraft.client.gui.DrawContext;
import java.awt.image.BufferedImage;

public final class CrosshairRenderer {
    private static String cachedData="";
    private static BufferedImage imported;
    private static final long START=System.nanoTime();
    private CrosshairRenderer(){}
    public static void render(DrawContext c,int sw,int sh){
        CrosshairConfig.Data d=CrosshairConfig.data;
        if(!d.modEnabled||!d.customCrosshair)return;
        int cx=sw/2+d.offsetX,cy=sh/2+d.offsetY,size=Math.max(1,d.size),col=withAlpha(d.color,d.alpha);
        if(d.uniqueCrosshair){
            if(!d.pngBase64.isBlank()){
                if(!d.pngBase64.equals(cachedData)){cachedData=d.pngBase64;imported=ImageProcessor.decode(cachedData);}
                if(imported!=null)drawImage(c,imported,cx,cy,size,col);
                else smoothRing(c,cx,cy,d.radius,size,d.thickness,col,d);
            }else if(hasCanvas(d.canvas))drawCanvas(c,d.canvas,cx,cy,size,col);
            else smoothRing(c,cx,cy,d.radius,size,d.thickness,col,d);
            return;
        }
        switch(d.preset){
            case "Triangle"->triangle(c,cx,cy,size,d,col);
            case "Ring"->smoothRing(c,cx,cy,d.radius,size,d.thickness,col,d);
            default->cross(c,cx,cy,size,d,col);
        }
    }
    private static int withAlpha(int c,int percent){return ((c>>>24)*percent/100<<24)|(c&0xFFFFFF);}
    private static void pixel(DrawContext c,int x,int y,int argb){if((argb>>>24)>0)c.fill(x,y,x+1,y+1,argb);}
    private static void smoothRing(DrawContext c,int cx,int cy,int radius,int size,int thickness,int color,CrosshairConfig.Data d){
        double scale=size/24.0,r=Math.max(1,radius*scale),t=Math.max(.65,thickness*scale),outer=r+t/2,inner=Math.max(0,r-t/2);
        int extent=(int)Math.ceil(outer+2);
        for(int y=-extent;y<=extent;y++)for(int x=-extent;x<=extent;x++){
            double coverage=coverageRing(x,y,inner,outer);
            if(coverage>0)pixel(c,cx+x,cy+y,alpha(color,coverage));
            if(d.outline&&d.outlineThickness>0){
                double out=coverageRing(x,y,outer,outer+d.outlineThickness),in=coverageRing(x,y,Math.max(0,inner-d.outlineThickness),inner);
                if(out>0||in>0)pixel(c,cx+x,cy+y,alpha(d.outlineColor,Math.max(out,in)));
            }
        }
        if(d.glintAnimation&&d.glintIntensity>0){
            double angle=(System.nanoTime()-START)/1_000_000_000.0*d.glintSpeed*Math.PI*2;
            double halfArc=Math.toRadians(Math.max(8,d.glintWidth)*.9);
            int steps=Math.max(24,(int)(r*halfArc*2));
            for(int i=0;i<=steps;i++){
                double a=angle-halfArc+2*halfArc*i/steps,fade=Math.sin(Math.PI*i/steps);
                double px=Math.cos(a)*r,py=Math.sin(a)*r;
                for(int yy=-2;yy<=2;yy++)for(int xx=-2;xx<=2;xx++){
                    double dist=Math.hypot(xx,yy),cov=Math.max(0,1.35-dist)*fade*d.glintIntensity/100.0;
                    if(cov>0)pixel(c,cx+(int)Math.round(px)+xx,cy+(int)Math.round(py)+yy,alpha(d.glintColor,cov));
                }
            }
        }
    }
    private static double coverageRing(int x,int y,double inner,double outer){
        double sum=0;for(int sy=0;sy<4;sy++)for(int sx=0;sx<4;sx++){
            double dx=x+(sx+.5)/4-.5,dy=y+(sy+.5)/4-.5,dist=Math.hypot(dx,dy);
            if(dist>=inner&&dist<=outer)sum++;
        }return sum/16.0;
    }
    private static int alpha(int c,double cov){return ((int)Math.max(0,Math.min(255,(c>>>24)*cov))<<24)|(c&0xFFFFFF);}
    private static void cross(DrawContext c,int x,int y,int size,CrosshairConfig.Data d,int color){
        int scale=Math.max(1,size/24),th=d.thickness*scale,g=d.gap*scale,len=Math.max(1,size/2);
        rect(c,x-len-g-th,y-th/2,th,len,color,d);rect(c,x+g,y-th/2,th,len,color,d);
        rect(c,x-th/2,y-len-g,th,len,color,d);rect(c,x-th/2,y+g,th,len,color,d);
    }
    private static void rect(DrawContext c,int x,int y,int w,int h,int color,CrosshairConfig.Data d){
        if(d.outline&&d.outlineThickness>0)c.fill(x-d.outlineThickness,y-d.outlineThickness,x+w+d.outlineThickness,y+h+d.outlineThickness,alpha(d.outlineColor,1));
        c.fill(x,y,x+w,y+h,color);
    }
    private static void triangle(DrawContext c,int x,int y,int size,CrosshairConfig.Data d,int color){
        int r=Math.max(2,size/2);line(c,x,y-r,x-r,y+r/2,color,d);line(c,x-r,y+r/2,x+r,y+r/2,color,d);line(c,x+r,y+r/2,x,y-r,color,d);
    }
    private static void line(DrawContext c,int x1,int y1,int x2,int y2,int col,CrosshairConfig.Data d){
        int n=Math.max(Math.abs(x2-x1),Math.abs(y2-y1));for(int i=0;i<=n;i++){int x=x1+(x2-x1)*i/Math.max(1,n),y=y1+(y2-y1)*i/Math.max(1,n);rect(c,x,y,Math.max(1,d.thickness),Math.max(1,d.thickness),col,d);}
    }
    private static boolean hasCanvas(int[][] p){if(p==null)return false;for(int[] row:p)if(row!=null)for(int v:row)if(v!=0)return true;return false;}
    private static void drawCanvas(DrawContext c,int[][] p,int cx,int cy,int size,int tint){
        int n=p.length,ox=cx-size/2,oy=cy-size/2;
        for(int y=0;y<n;y++)for(int x=0;x<n;x++)if(p[y][x]!=0){
            int src=p[y][x],rgb=(((src>>16&255)*(tint>>16&255)/255)<<16)|(((src>>8&255)*(tint>>8&255)/255)<<8)|((src&255)*(tint&255)/255);
            int x0=ox+x*size/n,y0=oy+y*size/n,x1=ox+(x+1)*size/n,y1=oy+(y+1)*size/n;
            c.fill(x0,y0,Math.max(x0+1,x1),Math.max(y0+1,y1),alpha((src&0xFF000000)|rgb,(tint>>>24)/255.0));
        }
    }
    private static void drawImage(DrawContext c,BufferedImage im,int cx,int cy,int size,int tint){
        int w=im.getWidth(),h=im.getHeight(),ox=cx-size/2,oy=cy-size/2;
        for(int y=0;y<size;y++)for(int x=0;x<size;x++){
            int sx=x*w/size,sy=y*h/size,src=im.getRGB(sx,sy),a=src>>>24;
            if(a<3)continue;
            int rgb=(((src>>16&255)*(tint>>16&255)/255)<<16)|(((src>>8&255)*(tint>>8&255)/255)<<8)|((src&255)*(tint&255)/255);
            pixel(c,ox+x,oy+y,alpha((a<<24)|rgb,(tint>>>24)/255.0));
        }
    }
}
