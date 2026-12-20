import java.awt.*;import java.awt.image.*;import java.io.*;import javax.imageio.*;import java.util.*;
class Base{
 static BufferedImage img(int w,int h){return new BufferedImage(w,h,2);}
 static BufferedImage get(String n)throws Exception{return ImageIO.read(new File("../../assets/"+n+".png"));}
 static void save(BufferedImage b,String n)throws Exception{File f=new File(n+".png");f.getAbsoluteFile().getParentFile().mkdirs();ImageIO.write(b,"png",f);}
 static Graphics2D g(BufferedImage b){return b.createGraphics();}
 static BufferedImage zoom(BufferedImage b,int z){var o=img(b.getWidth()*z,b.getHeight()*z);g(o).drawImage(b,0,0,o.getWidth(),o.getHeight(),null);return o;}
 static String[] names={"guardian","rune-archer","zombie","runner","knight"};
 static BufferedImage ref(int i)throws Exception{return get((i==0?"":"enemies/")+names[i]+"-idle");}
 public static void main(String[] args)throws Exception{
 var b=img(200,340);var p=g(b);p.setColor(new Color(0xb9ac98));p.fillRect(0,0,200,340);
 for(int i=0;i<5;i++)p.drawImage(ref(i),0,40*i,null);
 int j=0;for(String n:new String[]{"GOLEM","GIANT","CROWN"})p.drawImage(get("boss/"+n),64*j++,200,null);
 j=0;for(String n:new String[]{"wall_north_plain","wall_north_moss","corner_northwest","wall_west_plain","wall_east_plain","floor_plain"})p.drawImage(get("tiles/"+n),32*j++,270,null);
 p.drawImage(get("guardian-walk").getSubimage(0,0,160,40),0,300,null);save(zoom(b,3),"ref");}}

