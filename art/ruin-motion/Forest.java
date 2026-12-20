import java.awt.*;import java.awt.image.*;import java.util.*;import java.io.*;import javax.imageio.*;
class Forest extends Pix{
 static int deep=0x35472c,shade=0x506235,leaf=0x798c3e,sun=0xabbc54,lit=0xd2d879;
 static String path="one/forest/"; static Random rnd=new Random(212);
 static void bud(int x,int y,int s){
 line(deep,2,x,y,x+2*s,y-1);line(leaf,1,x,y-1,x+2*s,y-2);dot(sun,x+s,y-2);
 }
 static void moss(int x,int w,int h){
 for(int i=0;i<w;i++){
 int l=h+rnd.nextInt(3)-(i==0||i==w-1?2:0),u=2+rnd.nextInt(2);
 if(l<=u)continue;line(shade,1,x+i,u,x+i,l);line(leaf,1,x+i,u,x+i,l-2);line(sun,1,x+i,u,x+i,u+1);
 if(i%4==1)dot(lit,x+i,u);if(i%3==0)dot(leaf,x+i,l+1);
 }}
 static void ivy(int x,int y,int len,int sign){
 int last=x;
 for(int i=0;i<len;i++){
 int r=x+sign*(i<4?0:i<8?1:i<13?3:i<16?2:1);
 line(0x675a41,2,last+1,y+i,r+1,y+i+1);line(deep,1,last,y+i-1,r,y+i);
 if(i%3==1){int s=sign*(i%2==0?1:-1);int v=r+s;
 line(0x65593e,2,v+1,y+i+1,v+2*s+1,y+i+2);line(shade,2,v,y+i,v+2*s,y+i+1);line(leaf,1,v,y+i,v+2*s,y+i);
 dot(i%2==1?sun:lit,v+s,y+i);dot(deep,v+2*s,y+i+2);}
 last=r;
 }}
 static void tuft(int x,int y,int h){
 line(0x84764b,2,x-3,y+1,x+4,y+1);
 for(int j=-3;j<=3;j++){int t=y-1-rnd.nextInt(h);line(deep,1,x+j/2,y,x+j,t);line(j%2==0?leaf:shade,1,x+j/2,y-1,x+j,t-1);dot(j%2==0?sun:leaf,x+j,t-1);}
 line(leaf,1,x-2,y,x+2,y);dot(lit,x-1,y-1);
 }
 static void root(int...v){line(0x887446,3,v);line(0x69472f,2,v);line(0xae8050,1,v);}
 static BufferedImage file(String n)throws Exception{return ImageIO.read(new File(path+n+".png"));}
 static void stamp(String n,int x,int y)throws Exception{var b=file(n);p.drawImage(b,x,y,(int)(b.getWidth()*4.5),(int)(b.getHeight()*4.5),null);}
 public static void main(String[] args)throws Exception{
 var wall=get("tiles/wall_north_plain");
 String[] types={"clean","light","dense"};
 for(int i=0;i<3;i++){
 start(32);p.drawImage(wall,0,0,null);p.drawImage(wall,16,0,null);
 if(i==1){moss(2,7,5);moss(20,5,4);moss(26,3,3);}
 if(i==2){moss(0,14,6);moss(17,9,5);moss(27,4,5);bud(6,3,-1);bud(19,3,1);}
 save(a,path+"cap-"+types[i]);
 for(int j=0;j<2;j++)save(a.getSubimage(16*j,0,16,24),path+"native/cap-"+types[i]+"-"+j);
 }
 start(32);ivy(4,5,18,1);ivy(11,5,10,-1);bud(5,6,1);bud(10,6,-1);save(a,path+"ivy-left");save(flip(a),path+"ivy-right");
 start(32);tuft(5,22,6);tuft(11,22,3);tuft(25,22,4);save(a,path+"grass-a");
 start(32);tuft(19,22,5);tuft(13,22,3);save(a,path+"grass-b");
 start(32);root(9,17,11,22,14,24,17,29,25,30);root(12,23,20,23,23,26,29,27);root(11,22,10,26,12,30);bud(16,26,1);tuft(11,22,5);save(a,path+"roots-left");save(flip(a),path+"roots-right");
 start(32);line(0x867353,2,1,1,7,5,8,8,15,12,16,16);line(shade,1,1,1,7,5,8,8,15,12,16,16);line(shade,1,8,8,6,13,2,14);
 for(int[] v:new int[][]{{2,3},{4,4},{7,7},{11,11},{14,12},{5,13}}){bud(v[0],v[1],1);}
 dot(leaf,18,17);dot(leaf,3,9);save(a,path+"floor-fissure");
 start(32);tuft(11,9,5);tuft(12,15,4);tuft(10,27,6);save(a,path+"side-left");save(flip(a),path+"side-right");
 var old=ImageIO.read(new File("../../build/campaign.png"));save(old,"one/preview/before");
 use(img(2340,1080));p.drawImage(old,0,0,null);
 for(int x=540;x<1800;x++)for(int y=170;y<880;y++){
 int c=a.getRGB(x,y)&0xffffff;if((x>612&&x<1728)||!((c>>16)<135&&((c>>8)&255)>85&&(c&255)<75&&((c>>8)&255)>(c>>16)+15))continue;
 int u=x<900?x:2339-x;
 a.setRGB(x,y,u<558?old.getRGB(530,y):u<599?old.getRGB(x,320):old.getRGB(x,330));}
 for(int y:new int[]{176,383,590,797}){for(int off:new int[]{0,1}){int x=off==0?550:1729;int v=off==0?613:1729; p.drawImage(old,x,y,x+61,y+68,x,302,x+61,370,null);}} for(int x:new int[]{630,774,918,1323,1467,1611}){
 int i=x==630||x==1467?2:x==774||x==1611?1:0;
 stamp("cap-"+types[i],x,90);
 if(i==2)stamp(x==630?"ivy-left":"ivy-right",x,90);if(x==774)stamp("ivy-right",x,90);
 if(i!=0)stamp(x==630||x==1467?"grass-a":"grass-b",x,90);}
 stamp("roots-left",558,90);stamp("roots-right",1638,90);
 for(int y:new int[]{315,653}){stamp("side-left",558,y);stamp("side-right",1638,y+50);}
 stamp("floor-fissure",594,210);stamp("floor-fissure",594,498);
 save(a,"one/preview/after");
 var after=a;use(img(1240,608));p.setColor(new Color(0x152622));p.fillRect(0,0,1240,608);
 for(int j=0;j<2;j++){int y=42+300*j;p.setFont(new Font("Segoe UI",1,16));col(0xeee5ce);p.drawString(j==0?"ДО   /   Лесные руины":"ПОСЛЕ   /   Лесные руины",20,y-12);p.drawImage(j==0?old:after,20,y,1220,y+250,510,20,1710,270,null);}
 save(a,"one/preview/ruins-compare");
 start(10);for(int y=0;y<10;y++)for(int x=0;x<10;x++){double r=Math.hypot(x-4.5,y-4.5);if(r<4.7)dot(r>3.7?0x2d163f:r>3?0x8233c7:r>1.8?0xcd69ff:W,x,y);}
 box(W,4,2,2,6);box(W,2,4,6,2);save(a,"one/fx/mage-orb");
 var shot=a;var tile=get("tiles/floor_plain");use(img(160,64));for(int y=0;y<64;y++)for(int x=0;x<160;x++){int c=tile.getRGB(x%32,y%32);double t=x<96?1:.52;dot((int)((c>>16&255)*.74*t)*65536+(int)((c>>8&255)*.72*t)*256+(int)((c&255)*.91*t),x,y);}
 cut(get("enemies/mage-idle"),80,0,40,40,-73,12);for(int x:new int[]{60,113,139})p.drawImage(shot,x,26,null);save(zoom(a,2),"one/preview/orb-2x");
 }}


