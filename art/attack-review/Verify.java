import java.io.*;import java.awt.image.*;import java.nio.*;import java.nio.file.*;import javax.imageio.*;import javax.imageio.metadata.*;
class Verify{
public static void main(String[] args)throws Exception{
int count=0;
for(File f:new File("../enemy-motion").listFiles()){
 String n=f.getName();
 if(n.endsWith(".gif")){
 try(var stream=ImageIO.createImageInputStream(f)){
 var r=ImageIO.getImageReaders(stream).next();r.setInput(stream);int sum=0;
 for(int k=0;k<r.getNumImages(true);k++){
 var img=r.read(k);var m=r.getImageMetadata(k);
 var tree=(IIOMetadataNode)m.getAsTree(m.getNativeMetadataFormatName());
 int delay=Integer.parseInt(((IIOMetadataNode)tree.getElementsByTagName("GraphicControlExtension").item(0)).getAttribute("delayTime"));
 if(sum==(n.startsWith("mage")?109:66))ImageIO.write(img,"png",new File(n+".png"));
 sum+=delay;}
 System.out.println(n+" duration "+sum+" x 10ms");r.dispose();}}
 if(!n.endsWith(".png"))continue;
 var b=ImageIO.read(f);int w=b.getWidth();var raw=ByteBuffer.wrap(Files.readAllBytes(Path.of(n.replace(".png",".argb"))));
 if(w!=(n.contains("walk")?160:n.contains("windup")?120:80)||b.getHeight()!=160||!b.getColorModel().hasAlpha())throw new Error(n);
 for(int y=0;y<160;y++)for(int x=0;x<w;x++)if(raw.getInt()!=b.getRGB(x,y))throw new Error(n);
 for(int d=0;d<4;d++)for(int j=0;j<w/40;j++){
 int bottom=-1;
 for(int y=0;y<40;y++)for(int x=0;x<40;x++)if(b.getRGB(j*40+x,d*40+y)!=0){bottom=y;if(x==0||x==39)throw new Error(n);}
 if(bottom!=35)throw new Error(n);count++;
 }
}
System.out.println("Frames checked "+count);}}
