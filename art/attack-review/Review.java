import java.awt.*;
import java.awt.image.*;
import java.io.*;
import java.nio.*;
import java.nio.file.*;
import javax.imageio.*;
import javax.imageio.metadata.*;
import javax.imageio.stream.*;
import java.util.*;
class Review{
static File out=new File("../enemy-motion");
static BufferedImage read(String n,int w,int h,boolean little)throws Exception{
 ByteBuffer buf=ByteBuffer.wrap(Files.readAllBytes(Path.of(n))).order(little?ByteOrder.LITTLE_ENDIAN:ByteOrder.BIG_ENDIAN);
 var b=new BufferedImage(w,h,2);
 for(int y=0;y<h;y++)for(int x=0;x<w;x++)b.setRGB(x,y,buf.getInt());return b;
}
static BufferedImage img(String n)throws Exception{return ImageIO.read(new File(out,n+".png"));}
static void paint(Graphics2D g,BufferedImage b,int j,int d,int x,int y,int z){g.drawImage(b,x,y,x+40*z,y+40*z,j*40,d*40,j*40+40,d*40+40,null);}
static void gif(String name,boolean mg)throws Exception{
 var walk=img(name+"-walk");var wind=img(name+(mg?"-cast":"-dash")+"-windup");var hit=img(name+(mg?"-cast-release":"-dash"));
 var idle=ImageIO.read(new File("../../assets/enemies/"+name+"-idle.png"));
 var tile=read(mg?"castle.raw":"crypt.raw",384,112,true);
 var writer=ImageIO.getImageWritersBySuffix("gif").next();
 try(var stream=new FileImageOutputStream(new File(out,name+"-2x.gif"))){
 writer.setOutput(stream);writer.prepareWriteSequence(null);
 int tick=mg?15:10,period=tick*16;
 int[] edges=mg?new int[]{45,66,87,109,119,135}:new int[]{30,42,54,66,81,97};
 TreeSet<Integer> times=new TreeSet<>();for(int i=0;i<=period;i+=tick)times.add(i);for(int e:edges)times.add(e);
 for(int t:times){if(t==period)break;
 int p=0;while(p<6&&t>=edges[p])p++;
 var frame=new BufferedImage(512,316,BufferedImage.TYPE_INT_RGB);
 var g=frame.createGraphics();g.setColor(new Color(0x142328));g.fillRect(0,0,512,316);
 g.setColor(new Color(0xf6e8cc));g.setFont(new Font("Segoe UI",1,15));g.drawString(mg?"МАГ    /    ХОДЬБА":"БЫСТРЫЙ ЗОМБИ    /    ХОДЬБА",16,23);
 g.setFont(new Font("Segoe UI",1,13));
 g.setColor(new Color(0x91d5bd));for(int i=0;i<4;i++){String dir=new String[]{"ВНИЗ","ВЛЕВО","ВПРАВО","ВВЕРХ"}[i];g.drawString(dir,76+120*i-g.getFontMetrics().stringWidth(dir)/2,303);}
 g.setColor(new Color(p==4?0xffcd6b:0xf6e8cc));g.drawString(p==0||p==6?"СТОЙКА":p<4?"ПОДГОТОВКА   "+p+" / 3":mg?(p==4?"ВЫПУСК":"ВОЗВРАТ"):"РЫВОК   "+(p-3)+" / 2",16,163);
 for(int row=0;row<2;row++)for(int d=0;d<4;d++){
 int x=16+120*d,y=34+140*row;int u=64*d;
 g.drawImage(tile,x,y,x+120,y+104,u,0,u+60,52,null);
 if(row==0)paint(g,walk,t/tick%4,d,x+20,y+12,2);
 else if(p==0||p==6)paint(g,idle,d,0,x+20,y+12,2);
 else paint(g,p<4?wind:hit,p<4?p-1:p-4,d,x+20,y+12,2);
 }
 if(p==4){g.setColor(new Color(0xffcd6b));g.setStroke(new BasicStroke(2));g.drawRect(16,174,480,104);}
 g.dispose();
 var param=writer.getDefaultWriteParam();var meta=writer.getDefaultImageMetadata(new ImageTypeSpecifier(frame),param);
 var fmt=meta.getNativeMetadataFormatName();var tree=(IIOMetadataNode)meta.getAsTree(fmt);
 var ctrl=(IIOMetadataNode)tree.getElementsByTagName("GraphicControlExtension").item(0);
 ctrl.setAttribute("delayTime",""+(times.higher(t)-t));ctrl.setAttribute("disposalMethod","none");
 if(t==0){var ex=new IIOMetadataNode("ApplicationExtensions");var ext=new IIOMetadataNode("ApplicationExtension");ext.setAttribute("applicationID","NETSCAPE");ext.setAttribute("authenticationCode","2.0");ext.setUserObject(new byte[]{1,0,0});ex.appendChild(ext);tree.appendChild(ex);}
 meta.setFromTree(fmt,tree);writer.writeToSequence(new IIOImage(frame,null,meta),param);
 }
 writer.endWriteSequence();}writer.dispose();
}
public static void main(String[] args)throws Exception{
out.mkdirs();var sheet=new BufferedImage(720,640,1);var g=sheet.createGraphics();g.setColor(new Color(0xb7aba3));g.fillRect(0,0,720,640);
for(String n:new String[]{"runner","mage"}){
int x=0;
for(String s:n.equals("runner")?new String[]{"walk","dash-windup","dash"}:new String[]{"walk","cast-windup","cast-release"}){
String id=n+"-"+s;int w=s.equals("walk")?160:s.endsWith("windup")?120:80;
var b=read(id+".argb",w,160,false);ImageIO.write(b,"png",new File(out,id+".png"));g.drawImage(b,x,n.equals("runner")?0:320,2*w,320,null);x+=w*2;
}}
g.dispose();ImageIO.write(sheet,"png",new File("check.png"));gif("runner",false);gif("mage",true);
}}


