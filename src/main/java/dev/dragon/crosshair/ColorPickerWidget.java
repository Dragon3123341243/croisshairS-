package dev.dragon.crosshair;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.font.TextRenderer;
import java.awt.Color;
public final class ColorPickerWidget {
 private ColorPickerWidget(){}
 public static void render(DrawContext c,TextRenderer tr,int x,int y,CrosshairConfig.Data d){
  c.drawText(tr,"COLOR TARGET",x,y,0xFFE5E7EB,false);String[] targets={"MAIN","OUTLINE","GLINT"};
  for(int i=0;i<3;i++){int bx=x+i*92;c.fill(bx,y+14,bx+84,y+32,d.colorTarget.equals(targets[i])?0xFF16445A:0xCC252A34);c.drawText(tr,targets[i],bx+8,y+20,0xFFFFFFFF,false);}
  int col=get(d);float[] hsv=Color.RGBtoHSB(col>>16&255,col>>8&255,col&255,null);int sx=x,sy=y+48,sw=136,sh=96;
  for(int yy=0;yy<sh;yy++)for(int xx=0;xx<sw;xx++)c.fill(sx+xx,sy+yy,sx+xx+1,sy+yy+1,0xFF000000|Color.HSBtoRGB(hsv[0],xx/(float)(sw-1),1-yy/(float)(sh-1))&0xFFFFFF);
  for(int yy=0;yy<96;yy++)c.fill(x+146,y+48+yy,x+160,y+49+yy,0xFF000000|Color.HSBtoRGB(yy/95f,1,1)&0xFFFFFF);
  c.fill(x+Math.round(hsv[1]*135)-2,sy+Math.round((1-hsv[2])*95)-2,x+Math.round(hsv[1]*135)+3,sy+Math.round((1-hsv[2])*95)+3,0xFFFFFFFF);
  c.fill(x+144,y+48+Math.round(hsv[0]*95)-2,x+162,y+48+Math.round(hsv[0]*95)+3,0xFFFFFFFF);
  c.fill(x,y+152,x+42,y+176,col);c.drawText(tr,String.format("#%06X",col&0xFFFFFF),x+50,y+159,0xFFFFFFFF,false);
  for(int i=0;i<8;i++)c.fill(x+i*42,y+190,x+i*42+32,y+212,d.colorHistory[i]);
 }
 public static boolean click(double mx,double my,int x,int y,CrosshairConfig.Data d){
  if(my>=y+14&&my<y+32){int i=(int)((mx-x)/92);if(i>=0&&i<3){d.colorTarget=new String[]{"MAIN","OUTLINE","GLINT"}[i];return true;}}
  if(my>=y+48&&my<y+144&&mx>=x&&mx<x+136){float[] h=Color.RGBtoHSB(get(d)>>16&255,get(d)>>8&255,get(d)&255,null);h[1]=(float)((mx-x)/136);h[2]=1-(float)((my-y-48)/96);set(d,Color.HSBtoRGB(h[0],clamp(h[1]),clamp(h[2]))|0xFF000000);return true;}
  if(my>=y+48&&my<y+144&&mx>=x+146&&mx<x+160){float[] h=Color.RGBtoHSB(get(d)>>16&255,get(d)>>8&255,get(d)&255,null);h[0]=clamp((float)((my-y-48)/96));set(d,Color.HSBtoRGB(h[0],h[1],h[2])|0xFF000000);return true;}
  if(my>=y+190&&my<y+212){int i=(int)((mx-x)/42);if(i>=0&&i<8){set(d,d.colorHistory[i]);return true;}}return false;
 }
 public static void set(CrosshairConfig.Data d,int col){switch(d.colorTarget){case "OUTLINE"->d.outlineColor=col;case "GLINT"->d.glintColor=col;default->d.color=col;}System.arraycopy(d.colorHistory,0,d.colorHistory,1,7);d.colorHistory[0]=col;}
 private static int get(CrosshairConfig.Data d){return switch(d.colorTarget){case "OUTLINE"->d.outlineColor;case "GLINT"->d.glintColor;default->d.color;};}
 private static float clamp(float v){return Math.max(0,Math.min(1,v));}
}
