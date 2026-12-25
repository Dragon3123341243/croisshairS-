package dev.dragon.crosshair;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.Click;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class CrosshairScreen extends Screen {
 private enum Tab{STYLE,EDITOR,COLOR,SHARE}
 private Tab tab=Tab.STYLE;private int left,top;private String shareCode="",hexInput="",sizeInput="";private int shareScroll=0;private boolean hexEditing=false,sizeEditing=false;
 public CrosshairScreen(){super(Text.literal("Custom Crosshair"));}
 @Override protected void init(){left=(width-500)/2;top=(height-390)/2;sizeInput=""+CrosshairConfig.data.size;hexInput=String.format("#%06X",CrosshairConfig.data.color&0xFFFFFF);}
 @Override public void render(DrawContext c,int mx,int my,float delta){
  c.fill(0,0,width,height,0x55000000);c.fill(left,top,left+500,top+390,0xE012141A);c.fill(left,top,left+500,top+2,0xFF38BDF8);
  c.drawText(textRenderer,"CUSTOM CROSSHAIR",left+16,top+12,0xFFFFFFFF,false);
  String[] names={"STYLE","EDITOR","COLOR","SHARE"};for(int i=0;i<4;i++){int x=left+14+i*119;c.fill(x,top+34,x+110,top+56,tab.ordinal()==i?0xDD16445A:0xAA252A34);c.drawText(textRenderer,names[i],x+34,top+41,0xFFE5E7EB,false);}
  switch(tab){case STYLE->style(c);case EDITOR->EditorTab.render(c,textRenderer,left+18,top+76);case COLOR->color(c);case SHARE->ShareTab.render(c,textRenderer,left+18,top+76,shareCode,shareScroll);}
  c.fill(left+14,top+350,left+486,top+351,0xFF39414D);c.drawText(textRenderer,"RESET",left+20,top+365,0xFFFCA5A5,false);c.drawText(textRenderer,"SAVE & CLOSE",left+398,top+365,0xFF7DD3FC,false);
  super.render(c,mx,my,delta);
 }
 private void style(DrawContext c){
  var d=CrosshairConfig.data;toggle(c,"Custom Crosshair",d.customCrosshair,top+70);toggle(c,"Unique Crosshair",d.uniqueCrosshair,top+94);toggle(c,"Glint Animation",d.glintAnimation,top+118);
  c.drawText(textRenderer,"PRESET",left+18,top+151,0xFFB8C2CE,false);String[] p={"Crosshair","Triangle","Ring"};
  for(int i=0;i<3;i++){int x=left+18+i*155;c.fill(x,top+166,x+145,top+188,d.preset.equals(p[i])?0xDD16445A:0xAA252A34);c.drawText(textRenderer,p[i],x+42,top+173,0xFFFFFFFF,false);}
  slider(c,"Size",d.size,left+18,top+205,210,1,100);c.fill(left+250,top+202,left+318,top+222,0xFF252A34);c.drawText(textRenderer,sizeEditing?sizeInput:""+d.size,left+260,top+208,0xFFFFFFFF,false);
  slider(c,"Thickness",d.thickness,left+18,top+244,210,1,20);slider(c,"Gap",d.gap,left+250,top+244,210,0,40);
  slider(c,"Radius",d.radius,left+18,top+283,210,1,50);slider(c,"Outline width",d.outlineThickness,left+250,top+283,210,0,10);
  toggle(c,"Outline",d.outline,top+318);slider(c,"Alpha",d.alpha,left+250,top+318,210,0,100);
  slider(c,"Offset X",d.offsetX,left+18,top+335,210,-100,100);slider(c,"Offset Y",d.offsetY,left+250,top+335,210,-100,100);
 }
 private void toggle(DrawContext c,String name,boolean on,int y){c.drawText(textRenderer,name,left+20,y,0xFFE5E7EB,false);c.fill(left+280,y-3,left+342,y+14,on?0xFF166534:0xFF374151);c.drawText(textRenderer,on?"ON":"OFF",left+301,y+1,0xFFFFFFFF,false);}
 private void slider(DrawContext c,String name,int value,int x,int y,int w,int min,int max){c.drawText(textRenderer,name+": "+value,x,y,0xFFE5E7EB,false);int sx=x,sy=y+15;c.fill(sx,sy,sx+w,sy+3,0xFF39414D);int k=sx+(int)((value-min)/(double)(max-min)*w);c.fill(k-2,sy-3,k+3,sy+7,0xFF38BDF8);}
 private void color(DrawContext c){
  ColorPickerWidget.render(c,textRenderer,left+18,top+72,CrosshairConfig.data);
  c.fill(left+18,top+326,left+190,top+347,0xFF252A34);c.drawText(textRenderer,hexEditing?hexInput:String.format("#%06X",CrosshairConfig.data.color&0xFFFFFF),left+25,top+333,0xFFFFFFFF,false);
  c.fill(left+200,top+326,left+282,top+347,0xDD16445A);c.drawText(textRenderer,"APPLY",left+220,top+333,0xFFFFFFFF,false);c.fill(left+292,top+326,left+374,top+347,0xDD16445A);c.drawText(textRenderer,"COPY HEX",left+302,top+333,0xFFFFFFFF,false);
  slider(c,"Glint Speed x10",Math.round(CrosshairConfig.data.glintSpeed*10),left+18,top+292,210,0,50);
  slider(c,"Glint Brightness",CrosshairConfig.data.glintIntensity,left+250,top+292,210,0,100);
  slider(c,"Glint Width",CrosshairConfig.data.glintWidth,left+18,top+318,210,10,100);
 }
 @Override public boolean mouseClicked(Click click,boolean doubled){
  double mx=click.x(),my=click.y();if(click.button()!=0)return super.mouseClicked(click,doubled);
  if(my>=top+34&&my<=top+56){int i=(int)((mx-(left+14))/119);if(i>=0&&i<4)tab=Tab.values()[i];return true;}
  if(my>=top+350){if(mx<left+100){CrosshairConfig.reset();init();return true;}if(mx>left+380){CrosshairConfig.save();close();return true;}}
  var d=CrosshairConfig.data;
  if(tab==Tab.STYLE){
   if(my>=top+66&&my<top+90)d.customCrosshair=!d.customCrosshair;
   else if(my>=top+90&&my<top+114)d.uniqueCrosshair=!d.uniqueCrosshair;
   else if(my>=top+114&&my<top+138)d.glintAnimation=!d.glintAnimation;
   else if(my>=top+166&&my<top+190){int i=(int)((mx-(left+18))/155);if(i>=0&&i<3)d.preset=new String[]{"Crosshair","Triangle","Ring"}[i];}
   else if(my>=top+202&&my<top+224&&mx>=left+250&&mx<left+318){sizeEditing=true;sizeInput=""+d.size;}
   else if(my>=top+216&&my<top+235&&mx<left+235)d.size=sliderValue(mx,left+18,210,1,100);
   else if(my>=top+255&&my<top+275){if(mx<left+240)d.thickness=sliderValue(mx,left+18,210,1,20);else d.gap=sliderValue(mx,left+250,210,0,40);}
   else if(my>=top+294&&my<top+314){if(mx<left+240)d.radius=sliderValue(mx,left+18,210,1,50);else d.outlineThickness=sliderValue(mx,left+250,210,0,10);}
   else if(my>=top+315&&my<top+336){if(mx<left+240)d.outline=!d.outline;else d.alpha=sliderValue(mx,left+250,210,0,100);}
   else if(my>=top+333&&my<top+350){if(mx<left+240)d.offsetX=sliderValue(mx,left+18,210,-100,100);else d.offsetY=sliderValue(mx,left+250,210,-100,100);}
  }else if(tab==Tab.EDITOR){if(EditorTab.click(mx,my,left+18,top+76))return true;}
  else if(tab==Tab.COLOR){
   if(ColorPickerWidget.click(mx,my,left+18,top+72,d))return true;
   if(my>=top+326&&my<top+348){if(mx<left+190){hexEditing=true;}else if(mx<left+282)applyHex();else if(mx<left+374)MinecraftClient.getInstance().keyboard.setClipboard(hexInput);}
   if(my>=top+307&&my<top+326){if(mx<left+240)d.glintSpeed=sliderFloat(mx,left+18,210,0,5);else d.glintIntensity=sliderValue(mx,left+250,210,0,100);}
   if(my>=top+333&&my<top+350&&mx<left+240)d.glintWidth=sliderValue(mx,left+18,210,10,100);
  }else if(tab==Tab.SHARE){
   if(my>=top+102&&my<top+144){shareCode=MinecraftClient.getInstance().keyboard.getClipboard();shareScroll=0;}
   else if(my>=top+158&&my<top+184){if(mx<left+190){ShareTab.copy();shareCode=ShareTab.exportCode();}else ShareTab.paste();}
  }
  return true;
 }
 @Override public boolean mouseDragged(Click click,double dx,double dy){
  double mx=click.x()+dx,my=click.y()+dy;var d=CrosshairConfig.data;
  if(tab==Tab.EDITOR&&mx>=left+18&&mx<left+162&&my>=top+76&&my<top+220){EditorTab.paint(mx,my,left+18,top+76);return true;}
  if(tab==Tab.STYLE){
   if(my>=top+216&&my<top+235)d.size=sliderValue(mx,left+18,210,1,100);
   else if(my>=top+255&&my<top+275){if(mx<left+240)d.thickness=sliderValue(mx,left+18,210,1,20);else d.gap=sliderValue(mx,left+250,210,0,40);}
   else if(my>=top+294&&my<top+314){if(mx<left+240)d.radius=sliderValue(mx,left+18,210,1,50);else d.outlineThickness=sliderValue(mx,left+250,210,0,10);}
   else if(my>=top+315&&my<top+336){if(mx>=left+250)d.alpha=sliderValue(mx,left+250,210,0,100);}
   else if(my>=top+333&&my<top+350){if(mx<left+240)d.offsetX=sliderValue(mx,left+18,210,-100,100);else d.offsetY=sliderValue(mx,left+250,210,-100,100);}
   return true;
  }
  if(tab==Tab.COLOR){
   if(my>=top+307&&my<top+326){if(mx<left+240)d.glintSpeed=sliderFloat(mx,left+18,210,0,5);else d.glintIntensity=sliderValue(mx,left+250,210,0,100);return true;}
   if(my>=top+333&&my<top+350){d.glintWidth=sliderValue(mx,left+18,210,10,100);return true;}
  }
  return super.mouseDragged(click,dx,dy);
 }
 private int sliderValue(double mx,int x,int w,int min,int max){double f=Math.max(0,Math.min(1,(mx-x)/(double)w));return min+(int)Math.round(f*(max-min));}
 private float sliderFloat(double mx,int x,int w,float min,float max){double f=Math.max(0,Math.min(1,(mx-x)/(double)w));return min+(float)(f*(max-min));}
 private void applyHex(){try{String s=hexInput.startsWith("#")?hexInput.substring(1):hexInput;if(s.length()==6)ColorPickerWidget.set(CrosshairConfig.data,0xFF000000|(int)Long.parseLong(s,16));}catch(Exception ignored){}hexEditing=false;}
 @Override public boolean keyPressed(KeyInput input){
  int key=input.key();if(key==GLFW.GLFW_KEY_ESCAPE){close();return true;}
  if(tab==Tab.SHARE){
   if(key==GLFW.GLFW_KEY_V&&(input.modifiers()&GLFW.GLFW_MOD_CONTROL)!=0){shareCode=MinecraftClient.getInstance().keyboard.getClipboard();shareScroll=0;return true;}
   if(key==GLFW.GLFW_KEY_LEFT)shareScroll=Math.max(0,shareScroll-8);
   if(key==GLFW.GLFW_KEY_RIGHT)shareScroll=Math.min(Math.max(0,shareCode.length()-42),shareScroll+8);
  }
  if(hexEditing||sizeEditing){
   StringBuilder b=new StringBuilder(hexEditing?hexInput:sizeInput);
   if(key==GLFW.GLFW_KEY_BACKSPACE&&b.length()>0)b.deleteCharAt(b.length()-1);
   else if(key==GLFW.GLFW_KEY_V&&(input.modifiers()&GLFW.GLFW_MOD_CONTROL)!=0){b.setLength(0);b.append(MinecraftClient.getInstance().keyboard.getClipboard());}
   else if(key==GLFW.GLFW_KEY_ENTER){if(hexEditing)applyHex();else{try{CrosshairConfig.data.size=CrosshairConfig.clamp(Integer.parseInt(sizeInput),1,100);}catch(Exception ignored){}sizeEditing=false;}return true;}
   else {char ch=keyChar(key);if(ch!=0&&b.length()<8)b.append(ch);}
   if(hexEditing)hexInput=b.toString();else sizeInput=b.toString();return true;
  }
  return super.keyPressed(input);
 }
 private char keyChar(int k){if(k>=GLFW.GLFW_KEY_0&&k<=GLFW.GLFW_KEY_9)return (char)('0'+k-GLFW.GLFW_KEY_0);if(k>=GLFW.GLFW_KEY_A&&k<=GLFW.GLFW_KEY_F)return (char)('A'+k-GLFW.GLFW_KEY_A);if(k==GLFW.GLFW_KEY_7)return '7';return 0;}
 @Override public void close(){CrosshairConfig.save();super.close();}
 @Override public boolean shouldPause(){return false;}
}
