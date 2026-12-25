package dev.dragon.crosshair;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public final class CrosshairConfig {
    private static final Gson GSON=new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE=FabricLoader.getInstance().getConfigDir().resolve("custom_crosshair.json");
    public static Data data=new Data();
    private CrosshairConfig(){}
    public static class Data {
        public boolean modEnabled=true,customCrosshair=true,uniqueCrosshair=false,glintAnimation=true,outline=true;
        public String preset="Crosshair",pngBase64="";
        public int size=24,offsetX=0,offsetY=0,color=0xFF38BDF8,outlineColor=0xFF101820,glintColor=0xFFFFFFFF;
        public int thickness=2,gap=4,radius=10,outlineThickness=1,alpha=100;
        public float glintSpeed=1.0f;
        public int glintIntensity=80,glintWidth=35,removeBgTolerance=24,canvasResolution=32,brushSize=1;
        public int[][] canvas=new int[32][32];
        public int[] colorHistory={0xFF38BDF8,0xFFFFFFFF,0xFFFF5D73,0xFF8B5CF6,0xFF4ADE80,0xFFFFD166,0xFFFF8A3D,0xFFFF66CC};
        public String colorTarget="MAIN";
    }
    public static void load(){
        try{
            if(Files.exists(FILE)){Data loaded=GSON.fromJson(Files.readString(FILE),Data.class);if(loaded!=null)data=loaded;}
            normalize();
        }catch(Exception e){data=new Data();}
    }
    public static void normalize(){
        if(data==null)data=new Data();
        data.size=clamp(data.size,1,100);data.thickness=clamp(data.thickness,1,20);data.gap=clamp(data.gap,0,40);
        data.radius=clamp(data.radius,1,50);data.outlineThickness=clamp(data.outlineThickness,0,10);data.alpha=clamp(data.alpha,0,100);
        data.glintIntensity=clamp(data.glintIntensity,0,100);data.glintWidth=clamp(data.glintWidth,10,100);
        data.canvasResolution=validResolution(data.canvasResolution);
        if(data.canvas==null||data.canvas.length!=data.canvasResolution)data.canvas=new int[data.canvasResolution][data.canvasResolution];
        else for(int i=0;i<data.canvas.length;i++)if(data.canvas[i]==null||data.canvas[i].length!=data.canvasResolution)data.canvas[i]=new int[data.canvasResolution];
        if(data.pngBase64==null)data.pngBase64="";
        if(data.colorHistory==null||data.colorHistory.length!=8)data.colorHistory=new Data().colorHistory;
        if(data.colorTarget==null)data.colorTarget="MAIN";
    }
    public static int clamp(int v,int a,int b){return Math.max(a,Math.min(b,v));}
    public static int validResolution(int v){return v<=16?16:v<=32?32:v<=64?64:v<=128?128:256;}
    public static void save(){try{normalize();Files.createDirectories(FILE.getParent());Files.writeString(FILE,GSON.toJson(data));}catch(Exception e){System.err.println("[CustomCrosshair] Config save failed: "+e.getMessage());}}
    public static void reset(){data=new Data();save();}
}
