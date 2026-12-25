package dev.dragon.crosshair;

import net.minecraft.client.gui.DrawContext;
import java.awt.image.BufferedImage;

public final class CrosshairRenderer {
    private static final long START=System.currentTimeMillis();
    private static BufferedImage imported;
    private static String cachedData="";
    private CrosshairRenderer() {}

    public static void render(DrawContext c,int sw,int sh){
        var d=CrosshairConfig.data;if(!d.modEnabled||!d.customCrosshair)return;
        int x=sw/2+d.offsetX,y=sh/2+d.offsetY,s=Math.max(16,Math.min(1024,d.size)),color=d.color;
        if(d.uniqueCrosshair){
            if(d.pngBase64!=null&&!d.pngBase64.isBlank()){
                if(!d.pngBase64.equals(cachedData)){cachedData=d.pngBase64;imported=ImageProcessor.decode(cachedData);}
                if(imported!=null)drawImage(c,imported,x,y,Math.min(s,96),color);else uniqueRing(c,x,y,s,color,d);
            }else if(hasCanvas(d.canvas)) drawCanvas(c,d.canvas,x,y,Math.min(s,96),color); else uniqueRing(c,x,y,s,color,d);
        }else switch(d.preset){case "Triangle"->triangle(c,x,y,s,color);case "Ring"->ring(c,x,y,s,color);default->cross(c,x,y,s,color);}
    }
    private static void cross(DrawContext c,int x,int y,int s,int col){
        int a=Math.max(3,s/3),t=Math.max(1,s/14);
        c.fill(x-a,y-t/2,x-2,y+(t+1)/2,col);c.fill(x+2,y-t/2,x+a,y+(t+1)/2,col);
        c.fill(x-t/2,y-a,x+(t+1)/2,y-2,col);c.fill(x-t/2,y+2,x+(t+1)/2,y+a,col);
    }
    private static void ring(DrawContext c,int x,int y,int s,int col){
        int r=Math.max(4,s/2);for(int a=0;a<360;a+=3){double z=Math.toRadians(a);int px=x+(int)(Math.cos(z)*r),py=y+(int)(Math.sin(z)*r);c.fill(px,py,px+2,py+2,col);}
    }
    private static void triangle(DrawContext c,int x,int y,int s,int col){
        int r=Math.max(6,s/2);line(c,x,y-r,x-r,y+r/2,col);line(c,x-r,y+r/2,x+r,y+r/2,col);line(c,x+r,y+r/2,x,y-r,col);
    }
    private static void line(DrawContext c,int x1,int y1,int x2,int y2,int col){
        int n=Math.max(Math.abs(x2-x1),Math.abs(y2-y1));for(int i=0;i<=n;i++){int x=x1+(x2-x1)*i/Math.max(1,n),y=y1+(y2-y1)*i/Math.max(1,n);c.fill(x,y,x+2,y+2,col);}
    }
    private static void uniqueRing(DrawContext c,int x,int y,int s,int col,CrosshairConfig.Data d){
        int r=Math.max(7,s/2);for(int a=0;a<360;a+=4){double z=Math.toRadians(a);int px=x+(int)(Math.cos(z)*r),py=y+(int)(Math.sin(z)*r);c.fill(px,py,px+2,py+2,(col&0x00FFFFFF)|0x55000000);}
        if(!d.glintAnimation)return;
        double angle=(System.currentTimeMillis()-START)/1000.0*d.glintSpeed*150.0;
        for(int i=0;i<Math.max(8,d.glintWidth*2);i+=2){double z=Math.toRadians(angle+i);int px=x+(int)(Math.cos(z)*r),py=y+(int)(Math.sin(z)*r);int a=Math.max(20,d.glintIntensity*255/100);c.fill(px-1,py-1,px+2,py+2,(col&0x00FFFFFF)|(a<<24));}
    }
    private static boolean hasCanvas(int[][] pixels){for(int[] row:pixels)for(int p:row)if(p!=0)return true;return false;}
    private static void drawCanvas(DrawContext c,int[][] pixels,int cx,int cy,int size,int tint){
        double scale=size/32.0;int ox=cx-size/2,oy=cy-size/2;
        for(int y=0;y<32;y++)for(int x=0;x<32;x++){int p=pixels[y][x];if(p==0)continue;
            int rgb=(((p>>16&255)*(tint>>16&255)/255)<<16)|(((p>>8&255)*(tint>>8&255)/255)<<8)|((p&255)*(tint&255)/255);
            int px=ox+(int)(x*scale),py=oy+(int)(y*scale),ps=Math.max(1,(int)Math.ceil(scale));c.fill(px,py,px+ps,py+ps,0xFF000000|rgb);
        }
    }
    private static void drawImage(DrawContext c,BufferedImage im,int cx,int cy,int size,int tint){
        int w=im.getWidth(),h=im.getHeight(),step=Math.max(1,Math.max(w,h)/96);double scale=(double)size/Math.max(w,h);
        int ox=cx-(int)(w*scale/2),oy=cy-(int)(h*scale/2),tr=tint>>16&255,tg=tint>>8&255,tb=tint&255;
        for(int y=0;y<h;y+=step)for(int x=0;x<w;x+=step){int p=im.getRGB(x,y),a=p>>>24;if(a<8)continue;
            int rgb=(((p>>16&255)*tr/255)<<16)|(((p>>8&255)*tg/255)<<8)|((p&255)*tb/255);
            int px=ox+(int)(x*scale),py=oy+(int)(y*scale),ps=Math.max(1,(int)Math.ceil(step*scale));c.fill(px,py,px+ps,py+ps,(a<<24)|rgb);
        }
    }
}
