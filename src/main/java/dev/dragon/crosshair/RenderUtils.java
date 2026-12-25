package dev.dragon.crosshair;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.font.TextRenderer;

public final class RenderUtils {
    private RenderUtils() {}
    public static void panel(DrawContext c,int x,int y,int w,int h,int color){c.fill(x,y,x+w,y+h,color);}
    public static void text(DrawContext c,TextRenderer t,String s,int x,int y,int color){c.drawText(t,s,x,y,color,false);}
    public static void slider(DrawContext c,TextRenderer t,String label,int x,int y,int w,float value,float min,float max){
        text(c,t,label,x,y,0xFFE5E7EB); int sx=x+2,sy=y+15;
        panel(c,sx,sy,w-4,3,0xFF39414D);
        int knob=sx+Math.round((w-4)*((value-min)/(max-min)));
        panel(c,knob-2,sy-3,5,10,0xFF38BDF8);
    }
}
