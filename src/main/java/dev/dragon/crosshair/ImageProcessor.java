package dev.dragon.crosshair;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.file.Path;
import java.util.Base64;

public final class ImageProcessor {
    private ImageProcessor() {}
    public static String importPng(Path path,int tolerance)throws Exception{
        BufferedImage src=ImageIO.read(path.toFile());
        if(src==null)throw new IllegalArgumentException("Invalid image");
        int w=src.getWidth(),h=src.getHeight();
        if(w>1024||h>1024)throw new IllegalArgumentException("PNG must be 1024x1024 or smaller");
        int bg=src.getRGB(0,0),r=bg>>16&255,g=bg>>8&255,b=bg&255;
        boolean[][] seen=new boolean[w][h]; java.util.ArrayDeque<int[]> q=new java.util.ArrayDeque<>();
        for(int x=0;x<w;x++){q.add(new int[]{x,0});q.add(new int[]{x,h-1});}
        for(int y=0;y<h;y++){q.add(new int[]{0,y});q.add(new int[]{w-1,y});}
        while(!q.isEmpty()){
            int[] p=q.removeFirst();int x=p[0],y=p[1];
            if(x<0||y<0||x>=w||y>=h||seen[x][y])continue;
            int c=src.getRGB(x,y);
            if(Math.max(Math.abs((c>>16&255)-r),Math.max(Math.abs((c>>8&255)-g),Math.abs((c&255)-b)))>tolerance)continue;
            seen[x][y]=true;
            if(x>0)q.add(new int[]{x-1,y});if(x+1<w)q.add(new int[]{x+1,y});
            if(y>0)q.add(new int[]{x,y-1});if(y+1<h)q.add(new int[]{x,y+1});
        }
        BufferedImage out=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);
        for(int y=0;y<h;y++)for(int x=0;x<w;x++){int c=src.getRGB(x,y);out.setRGB(x,y,seen[x][y]?c&0x00FFFFFF:c);}
        ByteArrayOutputStream bytes=new ByteArrayOutputStream();ImageIO.write(out,"png",bytes);
        return Base64.getEncoder().encodeToString(bytes.toByteArray());
    }
    public static BufferedImage decode(String data){
        try{return data==null||data.isBlank()?null:ImageIO.read(new ByteArrayInputStream(Base64.getDecoder().decode(data)));}
        catch(Exception e){return null;}
    }
}
