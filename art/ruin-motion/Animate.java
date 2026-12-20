import java.awt.*;import java.awt.image.*;import java.io.*;import javax.imageio.*;import javax.imageio.metadata.*;import javax.imageio.stream.*;
class Animate extends Pix{
 static BufferedImage file(String n)throws Exception{return ImageIO.read(new File(n+".png"));}
 static String[] actions={"golem-smash","golem-dash","giant-sweep","giant-dash","crown-fan","crown-marks"};
 public static void main(String[] args)throws Exception{
 boolean boss=args.length>0;
 var file=new File(boss?"two/bosses-2x.gif":"one/preview/enemies-2x.gif");
 var writer=ImageIO.getImageWritersBySuffix("gif").next();
 try(var stream=new FileImageOutputStream(file)){
 writer.setOutput(stream);writer.prepareWriteSequence(null);
 for(int t=0;t<(boss?7:11);t++){
 int j=boss?t+4:t;
 var frame=new BufferedImage(boss?480:416,boss?320:520,1);
 var g=g(frame);g.setColor(new Color(0x162a2c));g.fillRect(0,0,480,520);
 for(int i=0;i<(boss?6:5);i++){
 int x=boss?160*(i%3):0,y=boss?160*(i/3):104*i;
 g.setColor(new Color((boss?i/2:i<2?0:i<4?1:2)==0?0xcbbfa6:(boss?i/2==1:i<4)?0x81977c:0x9c8d9d));
 g.fillRect(x+2,y+2,boss?156:412,boss?156:100);
 int k=j<4?0:j<7?1:2,idx=j<4?j:j<7?j-4:j-7;
 if(boss){
 String n=actions[i];var b=j>=9?get("boss/"+n.split("-")[0].toUpperCase()):file("two/boss/"+n+(k==1?"-windup":"-active")).getSubimage(idx*64,0,64,64);
 g.drawImage(b,x+16,y+16,128,128,null);
 }else for(int d=0;d<4;d++){
 var b=j>=9?ref(i).getSubimage(d*40,0,40,40):(i==3&&k==0?get("enemies/runner-walk"):file("one/enemies/"+Units.label(i,k))).getSubimage(idx*40,d*40,40,40);
 g.drawImage(b,12+d*104,y+12,80,80,null);
 }
 if(j==7){g.setColor(new Color(0xffda73));g.setStroke(new BasicStroke(3));g.drawRect(x+3,y+3,boss?154:410,boss?154:98);}
 }
 g.dispose();var param=writer.getDefaultWriteParam();var meta=writer.getDefaultImageMetadata(new ImageTypeSpecifier(frame),param);
 var fmt=meta.getNativeMetadataFormatName();var tree=(IIOMetadataNode)meta.getAsTree(fmt);
 var ctrl=(IIOMetadataNode)tree.getElementsByTagName("GraphicControlExtension").item(0);
 ctrl.setAttribute("delayTime",""+(boss?val(t,24,24,38,16,19,24,16):val(t,14,14,14,14,15,16,23,13,16,20,20)));ctrl.setAttribute("disposalMethod","none");
 if(t==0){var ex=new IIOMetadataNode("ApplicationExtensions");var ext=new IIOMetadataNode("ApplicationExtension");ext.setAttribute("applicationID","NETSCAPE");ext.setAttribute("authenticationCode","2.0");ext.setUserObject(new byte[]{1,0,0});ex.appendChild(ext);tree.appendChild(ex);}
 meta.setFromTree(fmt,tree);writer.writeToSequence(new IIOImage(frame,null,meta),param);
 }
 writer.endWriteSequence();}writer.dispose();
 }}

