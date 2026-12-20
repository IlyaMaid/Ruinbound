import java.awt.*;import java.awt.image.*;import java.util.*;
class Units extends Pix{
 static BufferedImage[] refs=new BufferedImage[5];static BufferedImage gw;
 static BufferedImage pose(int n,int d,int f){
 boolean left=d==1,side=left||d==2,up=d==3,walk=f<4;int r=left?2:d;
 var b=refs[n].getSubimage(r*40,0,40,40);start(40);
 int t=f-4,dx=walk?(side?0:sign[f]):side?val(t,0,-1,-2,2,1):0,dy=walk?(f%2==1?-1:0):val(t,0,1,1,0,0);
 if(n==4&&walk)dy=0;if(n==3){dx=side?val(t,0,-1,-1,1,0):0;dy=0;}
 if(n==1){dx=side?val(f,0,0,0,0,0,-1,-2,0,0):0;}
 if(n==0&&walk){
 var o=gw.getSubimage(f*40,r*40,40,40);
 p.drawImage(o,0,0,null);
 }else{
 int split=n==1?29:n==2?27:n==3?40:29;
 if(n==3)p.drawImage(b,dx,dy,null);else{
 cut(b,0,0,40,split,dx,dy);
 if(walk){
 for(int s:new int[]{-1,1}){
 int step=sign[f]*s,off=side?step*(n==2?3:2):0,lift=(bounce[f]==s?(n==2?1:3):0);
 int start=s<0?0:20; if(n==4&&side){if(s<0)cut(b,7,split,11,40-split,off,-lift);else cut(b,20,split,14,40-split,off,-lift);}else if(n==4&&s<0)cut(b,9,split,11,40-split,off,-lift);else cut(b,start,split,20,40-split,off,-lift);
 if(off!=0)line(n==4?J:0x583c33,2,20+s*4,split-2,20+s*4+off,split);
 }
 }else if(n==4){cut(b,9,split,9,40-split,0,0);cut(b,20,split,14,40-split,0,0);}else cut(b,0,split,40,40-split,0,0);
 }
 if(n==0){
 int x=side?val(t,17,12,10,33,27):val(t,9,7,6,12,10);
 int y=side?val(t,21,16,10,20,24):up?val(t,21,14,9,6,16):val(t,22,17,11,30,26);
 if(side){clear(12,21,13,7);box(0x706f57,13,20,11,8);}
 else clear(0,20,12,10);
 limb(0x685338,6,side?17+dx:8,16,x,y);
 line(0xaa8e56,2,side?16+dx:7,16,x-1,y);
 int h=5;
 box(0x292720,x-h,y-h,2*h,2*h);box(0x666653,x-h+1,y-h+1,2*h-2,2*h-2);
 box(0x99977e,x-h+1,y-h+1,2*h-2,h);box(0xc3bb99,x-h+2,y-h+1,h,2);
 for(int j=-2;j<4;j+=3)line(0x47473a,1,x+j,y,x+j,y+h-2);
 }else if(n==1){
 int x=side?32:32,y=side?19:19;
 if(walk){int z=sign[f];if(z!=0){cut(b,27,3,12,26,0,z);line(H,2,19,21,28,21+z);}}
 else{
 if(side){clear(28,14,12,11);line(0x614123,2,30+dx,11,34+dx,18,31+dx,26);}
 int grip=side?val(t,21,18,14,29,25):val(t,16,14,11,24,20);
 int bx=x+dx,by=y+dy;
 line(0xffdf9a,1,26+dx,4+dy,grip,by,27+dx,31+dy);
 limb(0x583c33,3,side?18:11,22+dy,grip,by);line(0xa56633,1,side?18:11,21+dy,grip,by-1);
 limb(0x785432,2,grip,by,bx,by);line(G,1,grip,by-1,bx,by-1);
 shine(bx,by,val(t,3,4,5,6,3));if(t==3){line(W,1,bx-6,by-5,bx-3,by-2);line(P,1,bx-6,by+5,bx-3,by+2);}
 }
 }else if(n==2){
 if(side)clear(26+dx,17+dy,15,10);else{clear(0,20+dy,12,9);clear(26+dx,20+dy,14,9);}
 for(int s:new int[]{-1,1}){
 int sx=side?(s<0?20:15):19+s*9+dx,sy=18+dy;
 int x=side?(walk?30+sign[f]*s*3:val(t,29,30,31,35,32))+(s<0?-2:0):19+s*(walk?12:val(t,12,14,15,7,10))+dx;
 int y=side?(walk?22+sign[f]*s*2:val(t,21,15,11,19,22))+s*2:walk?24+sign[f]*s*2:up?val(t,21,19,16,6,12):val(t,21,18,14,31,26);
 int ex=side?(sx+x)/2:19+s*(walk?12:val(t,12,14,14,12,12)),ey=(sy+y)/2+(side?2:0);
 limb(s<0&&side?X:Z,4,sx,sy,ex,ey,x,y);line(L,1,sx,sy-1,ex,ey-1,x,y-1);
 for(int l=-1;l<=1;l++){int fx=x+(side?2:2*l),fy=y+(side?2*l:up&&t==3?-2:2);line(K,2,fx,fy,fx+(side?1:0),fy+(side?0:up&&t==3?-1:1));dot(Z,fx,fy);}
 }
 }else if(n==3){
 int sx=side?18:27,sy=17;int x=side?val(t,9,7,5,36,29):val(t,32,34,35,23,29);
 int y=side?val(t,13,10,7,26,23):up?val(t,14,17,20,4,9):val(t,18,13,9,32,26);
 if(side)clear(0,11,10,15);else clear(30,13,10,17);
 int ex=side?(t<3?12:24):33,ey=(y+sy)/2+(side&&t>=3?3:-2);
 limb(Z,4,sx,sy,ex,ey,x,y);line(L,1,sx,sy-1,ex,ey-1,x,y-1);
 for(int q=-1;q<=1;q++){int u=x+(side?(t<3?-2:2):2*q),v=y+(side?2*q:up?-2:2);line(K,2,u,v,u,v+1);dot(L,u,v);}
 }else if(n==4){
 if(side){clear(12,25,9,4);box(J,13,25,7,5);box(0x9ba5ab,13,27,5,3);box(0x641f2f,19,25,3,6);box(K,17,30,2,4);box(K,18,33,3,2);}else clear(0,22,9,14);
 int x=walk?(side?13:8):side?val(t,15,12,10,26,21):val(t,8,7,7,12,10);
 int y=walk?23+sign[f]:val(t,19,16,14,20,23);
 int tx=walk?x+(side?5+sign[f]*2:-5):side?val(t,8,5,3,36,31):val(t,3,3,7,up?18:20,up?17:13);
 int ty=walk?Math.min(33,y+10):up?val(t,11,6,3,4,13):val(t,10,5,3,side?21:33,32);
 limb(J,4,side?11:8,19,x,y);line(0x9ba5ab,2,side?11:8,18,x,y-1);
 limb(J,3,x,y,tx,ty);line(I,2,x,y,tx,ty);
 int gx=(tx-x)/5,gy=(ty-y)/5;
 limb(0xcd903e,1,x+gx-gy,y+gy+gx,x+gx+gy,y+gy-gx);box(G,x+gx-1,y+gy-1,2,2);
 }
 }
 return left?flip(a):a;}
 static String label(int n,int k){return names[n]+(k==0?"-walk":n==1?(k==1?"-shot-windup":"-shot-release"):(k==1?"-melee-windup":"-melee-hit"));}
 public static void main(String[] args)throws Exception{
 gw=get("guardian-walk");var out=img(360,800);var pg=g(out);pg.setColor(new Color(0xb7ad9c));pg.fillRect(0,0,360,800);
 for(int n=0;n<5;n++){refs[n]=ref(n);
 for(int k=n==3?1:0;k<3;k++){
 int len=4-k;var b=img(40*len,160);
 for(int d=0;d<4;d++)for(int j=0;j<len;j++)g(b).drawImage(pose(n,d,j+(k==0?0:k==1?4:7)),j*40,d*40,null);
 save(b,"one/enemies/"+label(n,k));pg.drawImage(b,k==0?0:k==1?160:280,n*160,null);
 }}
 save(zoom(out,2),"units");}}




