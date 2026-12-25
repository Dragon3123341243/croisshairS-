package dev.dragon.crosshair;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.Click;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import javax.swing.JFileChooser;

public class CrosshairScreen extends Screen {
    private enum Tab{STYLE,EDITOR,COLOR,SHARE}
    private Tab tab=Tab.STYLE;private int left,top;private String codeBox="";
    public CrosshairScreen(){super(Text.literal("Custom Crosshair"));}
    @Override protected void init(){left=(width-360)/2;top=(height-280)/2;}

    @Override public void render(DrawContext c,int mx,int my,float delta){
        c.fill(0,0,width,height,0x55000000);c.fill(left,top,left+360,top+280,0xE012141A);c.fill(left,top,left+360,top+2,0xFF38BDF8);
        c.drawText(textRenderer,"CUSTOM CROSSHAIR",left+14,top+12,0xFFFFFFFF,false);
        String[] names={"STYLE","EDITOR","COLOR","SHARE"};
        for(int i=0;i<4;i++){int x=left+12+i*85;c.fill(x,top+34,x+80,top+54,tab.ordinal()==i?0xDD16445A:0xCC252A34);c.drawText(textRenderer,names[i],x+18,top+41,0xFFE5E7EB,false);}
        switch(tab){case STYLE->style(c);case EDITOR->editor(c);case COLOR->color(c);case SHARE->share(c);}
        c.fill(left+12,top+250,left+348,top+251,0xFF39414D);
        c.drawText(textRenderer,"RESET",left+18,top+261,0xFFFCA5A5,false);c.drawText(textRenderer,"SAVE & CLOSE",left+266,top+261,0xFF7DD3FC,false);
        super.render(c,mx,my,delta);
    }
    private void style(DrawContext c){
        var d=CrosshairConfig.data;toggle(c,"Custom Crosshair",d.customCrosshair,top+66);toggle(c,"Unique Crosshair",d.uniqueCrosshair,top+91);toggle(c,"Glint Animation",d.glintAnimation,top+116);
        c.drawText(textRenderer,"PRESET",left+16,top+150,0xFFB8C2CE,false);String[] p={"Crosshair","Triangle","Ring"};
        for(int i=0;i<3;i++){int x=left+16+i*108;c.fill(x,top+166,x+100,top+188,d.preset.equals(p[i])?0xDD16445A:0xCC252A34);c.drawText(textRenderer,p[i],x+9,top+173,0xFFE5E7EB,false);}
        RenderUtils.slider(c,textRenderer,"Size: "+d.size,left+16,top+201,150,d.size,16,1024);
        RenderUtils.slider(c,textRenderer,"Offset X: "+d.offsetX,left+190,top+201,150,d.offsetX,-100,100);
        RenderUtils.slider(c,textRenderer,"Offset Y: "+d.offsetY,left+16,top+226,150,d.offsetY,-100,100);
    }
    private void toggle(DrawContext c,String name,boolean on,int y){
        c.drawText(textRenderer,name,left+18,y,0xFFE5E7EB,false);c.fill(left+278,y-3,left+338,y+14,on?0xFF166534:0xFF374151);c.drawText(textRenderer,on?"ON":"OFF",left+298,y+1,0xFFFFFFFF,false);
    }
    private void editor(DrawContext c){
        int x=left+18,y=top+66,cell=5;c.fill(x-2,y-2,x+162,y+162,0xFF252A34);
        for(int yy=0;yy<32;yy++)for(int xx=0;xx<32;xx++){int col=CrosshairConfig.data.canvas[yy][xx];c.fill(x+xx*cell,y+yy*cell,x+(xx+1)*cell,y+(yy+1)*cell,col==0?(((xx+yy)%2==0)?0xFF343A45:0xFF2A303A):col);}
        c.fill(x+79,y-2,x+81,y+162,0x5538BDF8);c.fill(x-2,y+79,x+162,y+81,0x5538BDF8);
        c.drawText(textRenderer,"32x32 PIXEL CANVAS",left+195,top+70,0xFF7DD3FC,false);
        button(c,"BRUSH",left+195,top+92,138,true);button(c,"ERASER",left+195,top+116,138,false);button(c,"CLEAR",left+195,top+140,138,false);button(c,"IMPORT PNG",left+195,top+164,138,false);
        RenderUtils.slider(c,textRenderer,"Remove BG: "+CrosshairConfig.data.removeBgTolerance,left+195,top+194,138,CrosshairConfig.data.removeBgTolerance,0,100);
    }
    private void color(DrawContext c){
        var d=CrosshairConfig.data;c.drawText(textRenderer,"COLOR / TINT",left+18,top+70,0xFF7DD3FC,false);
        int[] colors={0xFF38BDF8,0xFFFFFFFF,0xFFFF5D73,0xFF8B5CF6,0xFF4ADE80,0xFFFFD166,0xFFFF8A3D,0xFFFF66CC};
        for(int i=0;i<8;i++){int x=left+20+(i%4)*78,y=top+94+(i/4)*38;c.fill(x,y,x+62,y+25,colors[i]);if(d.color==colors[i])c.fill(x-2,y-2,x+64,y+27,0xFF38BDF8);}
        c.drawText(textRenderer,String.format("HEX: #%06X",d.color&0xFFFFFF),left+20,top+180,0xFFE5E7EB,false);
        RenderUtils.slider(c,textRenderer,"Glint Speed: "+String.format("%.1fx",d.glintSpeed),left+20,top+190,145,d.glintSpeed,0,5);
        RenderUtils.slider(c,textRenderer,"Intensity: "+d.glintIntensity+"%",left+190,top+190,145,d.glintIntensity,0,100);
        RenderUtils.slider(c,textRenderer,"Glint Width: "+d.glintWidth+"%",left+20,top+220,145,d.glintWidth,10,100);
    }
    private void share(DrawContext c){
        c.drawText(textRenderer,"SHARE YOUR CROSSHAIR",left+18,top+72,0xFF7DD3FC,false);c.fill(left+18,top+98,left+342,top+133,0xFF252A34);
        c.drawText(textRenderer,codeBox.isBlank()?"Paste share code here...":trim(codeBox,48),left+24,top+111,0xFFE5E7EB,false);
        button(c,"COPY CODE",left+18,top+150,150,false);button(c,"PASTE & APPLY",left+190,top+150,150,true);
        c.drawText(textRenderer,"Includes preset, color and animation settings.",left+18,top+190,0xFF9CA3AF,false);
        c.drawText(textRenderer,"Imported PNG is embedded in the code.",left+18,top+205,0xFF9CA3AF,false);
    }
    private void button(DrawContext c,String s,int x,int y,int w,boolean active){c.fill(x,y,x+w,y+18,active?0xDD16445A:0xCC252A34);c.drawText(textRenderer,s,x+7,y+5,0xFFE5E7EB,false);}
    private String trim(String s,int n){return s.length()>n?s.substring(0,n)+"...":s;}

    @Override public boolean mouseClicked(Click click,boolean doubled){
        double mx=click.x(),my=click.y();if(click.button()!=0)return super.mouseClicked(click,doubled);
        if(my>=top+34&&my<=top+54){int i=(int)((mx-(left+12))/85);if(i>=0&&i<4)tab=Tab.values()[i];return true;}
        if(my>=top+250){if(mx<left+100){CrosshairConfig.reset();return true;}if(mx>left+245){CrosshairConfig.save();close();return true;}}
        var d=CrosshairConfig.data;
        if(tab==Tab.STYLE){
            if(my>=top+62&&my<top+88)d.customCrosshair=!d.customCrosshair;
            else if(my>=top+88&&my<top+113)d.uniqueCrosshair=!d.uniqueCrosshair;
            else if(my>=top+113&&my<top+139)d.glintAnimation=!d.glintAnimation;
            else if(my>=top+164&&my<top+190){int i=(int)((mx-(left+16))/108);if(i>=0&&i<3)d.preset=new String[]{"Crosshair","Triangle","Ring"}[i];}
            else if(my>=top+208&&my<=top+224){if(mx<left+175)d.size=slider(mx,left+18,146,16,1024);else d.offsetX=slider(mx,left+192,146,-100,100);}
            else if(my>=top+233&&my<=top+249)d.offsetY=slider(mx,left+18,146,-100,100);
        }else if(tab==Tab.EDITOR){
            if(mx>=left+18&&mx<left+178&&my>=top+66&&my<top+226){paint(mx,my);return true;}
            if(mx>left+190&&mx<left+345){if(my>=top+92&&my<top+114)d.brushSize=1;else if(my>=top+116&&my<top+138)d.brushSize=0;else if(my>=top+140&&my<top+162)d.canvas=new int[32][32];else if(my>=top+164&&my<top+186)importPng();else if(my>=top+194&&my<top+224)d.removeBgTolerance=slider(mx,left+197,134,0,100);}
        }else if(tab==Tab.COLOR){
            int[] colors={0xFF38BDF8,0xFFFFFFFF,0xFFFF5D73,0xFF8B5CF6,0xFF4ADE80,0xFFFFD166,0xFFFF8A3D,0xFFFF66CC};
            for(int i=0;i<8;i++){int x=left+20+(i%4)*78,y=top+94+(i/4)*38;if(mx>=x&&mx<=x+62&&my>=y&&my<=y+25)d.color=colors[i];}
            if(my>=top+199&&my<=top+215){if(mx<left+175)d.glintSpeed=sliderFloat(mx,left+22,141,0,5);else d.glintIntensity=slider(mx,left+192,141,0,100);}
            if(my>=top+229&&my<=top+245)d.glintWidth=slider(mx,left+22,141,10,100);
        }else if(tab==Tab.SHARE){
            if(my>=top+150&&my<top+170){if(mx<left+180)copyCode();else pasteCode();}
            else if(my>=top+98&&my<top+133)codeBox=MinecraftClient.getInstance().keyboard.getClipboard();
        }
        return true;
    }
    @Override public boolean mouseDragged(Click click,double dx,double dy){
        double mx=click.x()+dx,my=click.y()+dy;
        if(tab==Tab.EDITOR&&mx>=left+18&&mx<left+178&&my>=top+66&&my<top+226){paint(mx,my);return true;}
        var d=CrosshairConfig.data;
        if(tab==Tab.STYLE){
            if(my>=top+208&&my<=top+224){if(mx<left+175)d.size=slider(mx,left+18,146,16,1024);else d.offsetX=slider(mx,left+192,146,-100,100);return true;}
            if(my>=top+233&&my<=top+249){d.offsetY=slider(mx,left+18,146,-100,100);return true;}
        }
        if(tab==Tab.COLOR){
            if(my>=top+199&&my<=top+215){if(mx<left+175)d.glintSpeed=sliderFloat(mx,left+22,141,0,5);else d.glintIntensity=slider(mx,left+192,141,0,100);return true;}
            if(my>=top+229&&my<=top+245){d.glintWidth=slider(mx,left+22,141,10,100);return true;}
        }
        return super.mouseDragged(click,dx,dy);
    }
    private int slider(double mx,int x,int w,int min,int max){double f=Math.max(0,Math.min(1,(mx-x)/(double)w));return min+(int)Math.round(f*(max-min));}
    private float sliderFloat(double mx,int x,int w,float min,float max){double f=Math.max(0,Math.min(1,(mx-x)/(double)w));return min+(float)(f*(max-min));}
    private void paint(double mx,double my){
        int px=(int)((mx-(left+18))/5),py=(int)((my-(top+66))/5),v=CrosshairConfig.data.brushSize==0?0:CrosshairConfig.data.color;
        int r=CrosshairConfig.data.brushSize==0?1:CrosshairConfig.data.brushSize;
        for(int y=py-r+1;y<=py+r-1;y++)for(int x=px-r+1;x<=px+r-1;x++)if(x>=0&&x<32&&y>=0&&y<32)CrosshairConfig.data.canvas[y][x]=v;
    }
    private void copyCode(){
        String json=new com.google.gson.Gson().toJson(CrosshairConfig.data);
        MinecraftClient.getInstance().keyboard.setClipboard("CC1:"+java.util.Base64.getEncoder().encodeToString(json.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
    }
    private void pasteCode(){
        try{String s=MinecraftClient.getInstance().keyboard.getClipboard();if(!s.startsWith("CC1:"))return;
            String json=new String(java.util.Base64.getDecoder().decode(s.substring(4)),java.nio.charset.StandardCharsets.UTF_8);
            CrosshairConfig.Data parsed=new com.google.gson.Gson().fromJson(json,CrosshairConfig.Data.class);if(parsed!=null){CrosshairConfig.data=parsed;CrosshairConfig.save();}
        }catch(Exception ignored){}
    }
    private void importPng(){
        try{JFileChooser chooser=new JFileChooser();chooser.setDialogTitle("Import Crosshair PNG");chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("PNG images","png"));
            if(chooser.showOpenDialog(null)==JFileChooser.APPROVE_OPTION){CrosshairConfig.data.pngBase64=ImageProcessor.importPng(chooser.getSelectedFile().toPath(),CrosshairConfig.data.removeBgTolerance);CrosshairConfig.data.uniqueCrosshair=true;}
        }catch(Exception e){System.err.println("[CustomCrosshair] PNG import failed: "+e.getMessage());}
    }
    @Override public boolean keyPressed(net.minecraft.client.input.KeyInput input){
        if(input.key()==GLFW.GLFW_KEY_ESCAPE){close();return true;}
        if(tab==Tab.SHARE&&input.key()==GLFW.GLFW_KEY_V&&(input.modifiers()&GLFW.GLFW_MOD_CONTROL)!=0){codeBox=MinecraftClient.getInstance().keyboard.getClipboard();return true;}
        return super.keyPressed(input);
    }
    @Override public void close(){CrosshairConfig.save();super.close();}
    @Override public boolean shouldPause(){return false;}
}
