import javax.imageio.*;import java.io.*;import java.awt.image.*;import java.util.*;
class Audit extends Base{
 public static void main(String[] args)throws Exception{
 boolean boss=args.length>0;int w=boss?64:40,h=boss?1:4,num=0;
 String path=boss?"two/boss":"one/enemies";StringBuilder table=new StringBuilder("Файл;Кадр;Лист;Опора от левого нижнего угла;Кадр события (с 1)\n");
 for(File f:new TreeSet<File>(Arrays.asList(new File(path).listFiles()))){
 var b=ImageIO.read(f);String n=f.getName();int len=n.contains("walk")?4:n.contains("windup")?3:2;
 if(b.getWidth()!=w*len||b.getHeight()!=h*w||!b.getColorModel().hasAlpha())throw new Error(n);
 table.append(n+";"+w+"x"+w+";"+b.getWidth()+"x"+b.getHeight()+";("+w/2+",4);"+(len==2?"1":"—")+"\n");
 for(int d=0;d<h;d++)for(int j=0;j<len;j++){
 int yb=-1,xt=w,xr=0,yt=w;
 for(int y=0;y<w;y++)for(int x=0;x<w;x++)if((b.getRGB(x+j*w,y+d*w)>>>24)>0){yb=y;xt=Math.min(xt,x);xr=Math.max(xr,x);yt=Math.min(yt,y);}
 if(yb<0)throw new Error(n);if((!boss&&yb!=35)||xt==0||xr==w-1||yt==0)System.out.println(n+" "+d+"/"+j+" "+xt+"-"+xr+" y "+yt+"-"+yb);num++;
 }}
 System.out.println(num);java.nio.file.Files.writeString(java.nio.file.Path.of(boss?"two/boss.csv":"one/enemies.csv"),"\ufeff"+table);
 }} 
