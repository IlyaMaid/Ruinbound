import java.awt.*;import java.awt.image.*;
class Boss extends Pix{
 static BufferedImage o;
 static void torso(int l,int r,int top,int bottom,int shift,int drop,int skew){
 for(int y=top;y<bottom;y++){
 int dx=(int)Math.round(shift+skew*(bottom-y)/(double)(bottom-top));
 int dest=y+(int)Math.round(drop*(bottom-y)/(double)(bottom-top));
 cut(o,l,y,r-l,1,dx,dest-y);
 }}
 static void golem(int t,boolean dash){
 int drop=dash?val(t,2,6,11,7,6):val(t,3,1,0,9,6);
 cut(o,14,50,36,14,0,0);
 torso(16,48,0,51,0,drop,0);
 for(int s:new int[]{-1,1}){
 int x=32+s*(dash?val(t,22,21,19,12,15):val(t,23,22,20,16,19)),y=dash?val(t,39,34,32,41,38):val(t,30,18,10,52,49);
 int ax=32+s*20,ay=24+drop/2;
 cut(o,s<0?0:48,12,16,20,0,drop/2);
 limb(0x6a4830,8,ax,ay,x,y);line(0xba864f,3,ax-2,ay,x-2,y);
 cut(o,s<0?0:48,38,16,14,x-8-(s<0?0:48),y-45);
 box(0x504933,x-7,y+3,14,2);box(0xdac594,x-5,y-5,8,2);
 for(int j=-4;j<=4;j+=4)box(0x534b40,x+j,y-1,2,5);
 if(t==2||t==3)line(dash?0xffdb68:0xc986ff,2,x-5,y-3,x+4,y-3);
 }
 if(dash){orb(0x653323,32,31+drop/2,8);orb(0xff9541,32,31+drop/2,6);orb(0xffec94,32,31+drop/2,4);orb(W,32,31+drop/2,2);}
 else shine(32,31+drop/2,val(t,4,6,9,7,5));
 }
 static void cleaver(int x,int y,int angle){
 var prev=p.getTransform();p.translate(x,y);p.rotate(Math.toRadians(angle));
 limb(0x854c27,3,0,3,0,-12);box(G,-2,-7,4,2);
 p.drawImage(o.getSubimage(48,44,14,18),-7,-26,14,18,null);
 p.setTransform(prev);}
 static void giant(int t,boolean dash){
 int bend=dash?val(t,-2,-5,-8,12,10):val(t,1,3,5,-4,-1);
 int drop=dash?val(t,3,7,10,8,6):val(t,2,1,2,5,3);
 cut(o,14,48,34,16,0,0);
 torso(16,48,0,49,0,drop,bend);
 int ax=18+(int)(bend*.72),ay=22+drop/2;
 line(X,9,ax,ay,ax+5,ay+2);line(Z,5,ax,ay,ax+5,ay+2);int fx=dash?val(t,8,7,6,10,9):val(t,8,9,13,7,9),fy=dash?val(t,43,38,34,32,37):val(t,42,37,32,44,42);
 limb(X,9,ax,ay,fx,30,fx,fy);line(Z,5,ax,ay,fx,30,fx,fy);line(L,2,ax-1,ay-1,fx-1,29);
 cut(o,2,42,10,10,fx-7,fy-47);
 int x=dash?val(t,49,47,45,51,48):val(t,48,48,45,30,29),y=dash?val(t,32,31,31,31,32):val(t,32,33,30,34,39);
 limb(X,9,46+bend/2,ay,x,y);line(Z,5,46+bend/2,ay,x,y);
 cleaver(x,y,dash?val(t,174,166,154,170,165):val(t,165,10,22,-91,-123));
 limb(X,5,x-2,y,x+2,y);line(L,1,x-2,y-1,x+2,y-1);
 }
 static void crown(int t,boolean floor){
 int dy=floor?val(t,1,2,3,8,4):val(t,3,2,1,4,2);
 cut(o,8,46,48,18,0,0);torso(16,48,0,48,0,dy,0);
 for(int s:new int[]{-1,1}){
 int x=32+s*(floor?val(t,19,16,13,18,18):val(t,20,22,23,21,20)),y=floor?val(t,37,41,43,50,44):val(t,35,29,23,30,33);
 limb(0x472467,9,32+s*13,29+dy/2,x,y);line(0x9861cc,4,32+s*13,29+dy/2,x,y);
 box(0xe9ac52,32+s*13-5,26+dy/2,10,4);box(0xffedac,32+s*13-3,26+dy/2,6,2);
 if(s<0){
 int tipX=floor?val(t,10,14,18,19,15):x,tipY=floor?val(t,20,28,52,52,51):val(t,16,11,7,12,15);
 limb(0x8c572b,3,tipX,tipY,x,y,x,Math.min(56,y+(tipY<y?13:-16)));
 line(G,1,tipX,tipY,x,y);line(G,2,tipX-5,tipY,tipX,tipY+(tipY<y?5:-5),tipX+5,tipY);
 shine(tipX,tipY,val(t,4,5,6,7,4));
 }
 box(K,x-4,y-3,8,7);box(0xb7cbd2,x-3,y-2,6,4);
 if(!floor&&s>0)shine(x,y-6,val(t,3,4,5,6,3));
 }
 if(floor){
 int y=val(t,44,48,51,53,50),r=val(t,5,8,12,16,8);
 line(0xff9052,2,32-r,y,32,y-5,32+r,y,32,y+5,32-r,y);line(0xffdc77,1,32-r+2,y,32,y-4,32+r-2,y,32,y+4,32-r+2,y);orb(W,32,y,2);
 }else{
 for(int i=-2;i<=2;i++)shine(32+i*9,val(t,38,34,32,40,38)+Math.abs(i)*3,val(t,2,3,3,4,2));
 }}
 public static void main(String[] args)throws Exception{
 var review=img(320,384);var pg=g(review);pg.setColor(new Color(0xafab9a));pg.fillRect(0,0,320,384);
 for(int i=0;i<6;i++){
 String n=Animate.actions[i];o=get("boss/"+n.split("-")[0].toUpperCase());var strip=img(320,64);
 for(int j=0;j<5;j++){start(64);if(i<2)golem(j,i==1);else if(i<4)giant(j,i==3);else crown(j,i==5);g(strip).drawImage(a,j*64,0,null);}
 save(strip.getSubimage(0,0,192,64),"two/boss/"+n+"-windup");save(strip.getSubimage(192,0,128,64),"two/boss/"+n+"-active");pg.drawImage(strip,0,64*i,null);
 }save(zoom(review,2),"two/bosses-2x");}}






