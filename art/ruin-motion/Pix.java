import java.awt.*;import java.awt.image.*;import java.util.*;
class Pix extends Base{
 static BufferedImage a;static Graphics2D p;
 static int K=0x221e22,J=0x53566a,I=0xe6e6db,G=0xffcf65,H=0x905338,X=0x596545,Z=0x94a46d,L=0xced694,P=0xe995ff,Q=0x613581,W=0xfffaff;
 static void use(BufferedImage b){a=b;p=g(a);}
 static void start(int w){use(img(w,w));}
 static void col(int c){p.setColor(new Color(c));}
 static void box(int c,int x,int y,int w,int h){col(c);p.fillRect(x,y,w,h);}
 static void dot(int c,int x,int y){box(c,x,y,1,1);}
 static void line(int c,int r,int...v){col(c);p.setStroke(new BasicStroke(r,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));for(int i=2;i<v.length;i+=2)p.drawLine(v[i-2],v[i-1],v[i],v[i+1]);}
 static void limb(int c,int r,int...v){line(K,r+2,v);line(c,r,v);}
 static void orb(int c,int x,int y,int r){for(int j=-r;j<=r;j++)box(c,x-r+Math.abs(j),y+j,2*(r-Math.abs(j))+1,1);}
 static BufferedImage flip(BufferedImage b){int w=b.getWidth(),h=b.getHeight();var o=img(w,h);g(o).drawImage(b,w,0,-w,h,null);return o;}
 static void cut(BufferedImage b,int x,int y,int w,int h,int dx,int dy){p.drawImage(b.getSubimage(x,y,w,h),x+dx,y+dy,null);}
 static void clear(int x,int y,int w,int h){p.setComposite(AlphaComposite.Clear);p.fillRect(x,y,w,h);p.setComposite(AlphaComposite.SrcOver);}
 static int[] sign={1,0,-1,0},bounce={0,1,0,-1};
 static int val(int t,int...v){return v[t];}
 static void shine(int x,int y,int r){orb(Q,x,y,r);orb(0xb563f1,x,y,r-1);orb(P,x,y,r-2);orb(W,x,y,r-3);if(r>=5){line(W,1,x-r,y,x+r,y);line(W,1,x,y-r,x,y+r);dot(W,x-4,y-4);dot(P,x+4,y+4);}}
}
