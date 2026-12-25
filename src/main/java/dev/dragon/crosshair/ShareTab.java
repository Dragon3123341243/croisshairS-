package dev.dragon.crosshair;
import com.google.gson.Gson;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.font.TextRenderer;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
public final class ShareTab {
 private static final Gson GSON=new Gson();private ShareTab(){}
 public static String exportCode(){return "CC1:"+Base64.getEncoder().encodeToString(GSON.toJson(CrosshairConfig.data).getBytes(StandardCharsets.UTF_8));}
 public static boolean applyCode(String code){try{if(code==null||!code.startsWith("CC1:"))return false;byte[] b=Base64.getDecoder().decode(code.substring(4).trim());if(b.length>4_000_000)return false;CrosshairConfig.Data d=GSON.fromJson(new String(b,StandardCharsets.UTF_8),CrosshairConfig.Data.class);if(d==null)return false;CrosshairConfig.data=d;CrosshairConfig.normalize();CrosshairConfig.save();return true;}catch(Exception e){return false;}}
 public static void render(DrawContext c,TextRenderer tr,int x,int y,String code,int scroll){c.drawText(tr,"SHARE YOUR CROSSHAIR",x,y,0xFF7DD3FC,false);c.fill(x,y+26,x+324,y+68,0xAA252A34);String s=code==null||code.isEmpty()?"Click field, then Ctrl+V":code.substring(Math.min(scroll,Math.max(0,code.length()-1)),Math.min(code.length(),scroll+42));c.enableScissor(x+5,y+29,x+319,y+65);c.drawText(tr,s,x+8,y+43,0xFFE5E7EB,false);c.disableScissor();c.fill(x,y+82,x+150,y+106,0xDD16445A);c.drawText(tr,"COPY CODE",x+44,y+90,0xFFFFFFFF,false);c.fill(x+174,y+82,x+324,y+106,0xDD16445A);c.drawText(tr,"PASTE & APPLY",x+197,y+90,0xFFFFFFFF,false);c.drawText(tr,"The complete code stays in the field and clipboard.",x,y+125,0xFF9CA3AF,false);}
 public static void copy(){MinecraftClient.getInstance().keyboard.setClipboard(exportCode());}
 public static boolean paste(){return applyCode(MinecraftClient.getInstance().keyboard.getClipboard());}
}
