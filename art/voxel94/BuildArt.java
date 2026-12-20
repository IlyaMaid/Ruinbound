import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.util.*;

/** Offline sprite packing and pixel ornament authoring. Run from project root with JDK 21. */
public class BuildArt {
    static final Path OUT = Path.of("assets/rooms94");
    static final Map<String,BufferedImage> art = new LinkedHashMap<>();
    static Path source;
    static BufferedImage img;
    static Graphics2D g;

    static BufferedImage load(String path) throws IOException {
        return ImageIO.read(source.resolve(path + ".png").toFile());
    }

    static BufferedImage sprite(String name, int w, int h) {
        if (g != null) g.dispose();
        img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        g = img.createGraphics();
        art.put(name,img);
        return img;
    }

    static void block(int color, int x, int y, int w, int h) {
        g.setColor(new Color(color));
        g.fillRect(x,y,w,h);
    }

    static void stamp(BufferedImage src, int sx, int sy, int w, int h, int x, int y) {
        g.drawImage(src,x,y,x+w,y+h,sx,sy,sx+w,sy+h,null);
    }

    static void prop(String name, String file, int x, int y, int w, int h) throws IOException {
        sprite(name,w,h);
        stamp(load("props/sheets/"+file),x,y,w,h,0,0);
    }

    static void pack(String name, int width) throws IOException {
        art.remove("top_m000_nesw");
        if(name.equals("forest")) { art.remove("pillar"); art.remove("niche"); art.remove("socket"); }
        if(name.equals("castle")) art.remove("altar");
        var page = new BufferedImage(width,1024,BufferedImage.TYPE_INT_ARGB);
        var pen = page.createGraphics();
        int x=0,y=0,line=0;
        var index = new StringBuilder();
        var sprites = new ArrayList<>(art.entrySet());
        sprites.sort(Comparator.comparingInt(entry -> -entry.getValue().getHeight()));
        for (var item : sprites) {
            var pic=item.getValue();
            int w=pic.getWidth(),h=pic.getHeight();
            if (x+w>width) { x=0; y+=line+2; line=0; }
            pen.drawImage(pic,x,y,null);
            index.append(item.getKey()).append("\n  bounds: ").append(x).append(", ").append(y)
                .append(", ").append(w).append(", ").append(h).append("\n");
            x+=w+2;
            line=Math.max(line,h);
        }
        pen.dispose();
        int height=y+line;
        ImageIO.write(page.getSubimage(0,0,width,height),"png",OUT.resolve(name+".png").toFile());
        Files.writeString(OUT.resolve(name+".atlas"),name+".png\nsize: "+width+", "+height+
            "\nformat: RGBA8888\nfilter: Nearest, Nearest\nrepeat: none\n"+index);
        System.out.println(name+" "+art.size()+" regions "+width+"x"+height);
        art.clear();
    }

    static void common() throws IOException {
        // Preserve the crate's top and lower lip on a 24 px collision footprint.
        BufferedImage crate=load("props/sheets/crate_still");
        sprite("crate",24,32);
        stamp(crate,16,22,12,16,0,0);
        stamp(crate,36,22,12,16,12,0);
        stamp(crate,16,48,12,16,0,16);
        stamp(crate,36,48,12,16,12,16);
        block(0x37212a,0,10,24,2);
        for (int i=0;i<9;i++) {
            block(0x43252a,2+i*2,26-i*2,5,4);
            block(0xa06239,2+i*2,26-i*2,4,2);
        }
        for(int x:new int[]{2,20}) for(int y:new int[]{12,28}) block(0xdba462,x,y,2,2);
        for(int x:new int[]{6,14}) block(0x84472f,x,2,2,6);
        block(0x49252b,0,0,24,2); block(0x49252b,0,0,2,32); block(0x49252b,22,0,2,32);
        block(0x965733,2,29,20,2); block(0x603329,2,14,2,14); block(0x603329,20,14,2,14);
        block(0xe4ae65,3,2,18,1);

        BufferedImage chest=load("props/sheets/chest_deco_open");
        for (int i:new int[]{0,7}) {
            sprite(i==0?"chest":"opened",24,34);
            int base=i*64;
            for(int j=0;j<2;j++) {
                stamp(chest,base+(j==0?16:36),22,12,18,j*12,0);
                stamp(chest,base+(j==0?16:36),48,12,16,j*12,18);
            }
            if (i==7) {
                block(0x4d2530,0,1,24,20);
                block(0x9c5030,2,3,20,10);
                block(0x271827,2,12,20,9);
                for(int x:new int[]{3,9,15,19}) block(0xd68422,x,17,4,4);
                for(int x:new int[]{4,7,12,18}) block(0xffe26b,x,15+(x%3),3,3);
            } else {
                block(0x3f1e2b,0,11,24,2);
                block(0xc17030,2,13,20,6); block(0xe3aa4d,3,13,18,2);
            }
            block(0x43242b,0,32,24,2);
            for (int k:new int[]{2,20}) {
                block(0xb67835,k,14,2,17);
                block(0xffcd61,k,14,2,3);
            }
            block(0x40252c,8,21,8,8);
            block(0xe49d3d,9,22,6,6);
            block(0xffe281,9,22,6,2);
            block(0x612f31,11,24,2,3);
        }
        sprite("shadow",24,8);
        g.setColor(new Color(10,9,23,96));
        g.fillRect(0,2,24,4); g.fillRect(3,0,18,2); g.fillRect(3,6,18,2);
        sprite("edge",32,32);
        for(int i=0;i<16;i++) {
            g.setColor(new Color(8,10,25,(int)(130*Math.exp(-i*.26))));
            g.fillRect(0,i*2,32,2);
        }
        for (String side:new String[]{"west","east"}) {
            sprite(side,32,32);
            for (int x=0;x<32;x++) for (int y=0;y<32;y++)
                img.setRGB(x,y,art.get("edge").getRGB(y,side.equals("west")?x:31-x));
        }
        for(int i=0;i<3;i++) {
            sprite("crack"+i,32,32);
            Random r=new Random(13+i);
            int x=8+i*5;
            for(int y=1;y<30-5*i;y+=2) {
                x+=r.nextInt(3)*2-2+(i==2?-1:0);
                g.setColor(new Color(12,13,28,125));
                g.fillRect(x,y,2,3);
                if (y==13 || y==21) for(int j=1;j<5;j++) g.fillRect(x+j*(y==13?2:-2),y-j,2,2);
                g.setColor(new Color(255,244,204,35)); g.fillRect(x+2,y,2,2);
            }
        }
        pack("common",128);
    }

    static void masonry(String theme) throws IOException {
        for(int i=0;i<32;i++) {
            BufferedImage tile=load("environment/tiles/floor_"+(i<16?"stone":"moss")+"_r"+(i/4%4)+"c"+i%4);
            sprite("slab"+i,32,32);
            stamp(tile,0,0,32,32,0,0);
            g.setColor(switch (theme) {
                case "forest" -> new Color(51,63,46,65);
                case "crypt" -> new Color(19,23,50,100);
                default -> new Color(44,40,65,56);
            });
            g.fillRect(0,0,32,32);
        }
        for (String part:new String[]{"face_lower_mid","face_upper_mossy","face_upper_mid","top_m017_ew",
                "top_m068_ns","top_m020_nw_notch-se","top_m080_ne_notch-sw","top_m005_sw_notch-ne",
                "top_m065_es_notch-nw","top_m000_nesw"}) {
            sprite(part,32,32);
            stamp(load("environment/tiles/wall_"+part),0,0,32,32,0,0);
        }
        boolean castle=theme.equals("castle");
        int offset=castle?0:4;
        int grout=theme.equals("forest")?0x26312b:castle?0x252236:0x1e1e33;
        int rim=theme.equals("forest")?0x72795e:castle?0x74718b:0x595972;
        int brick=theme.equals("forest")?0x4c5645:castle?0x4c4864:0x343448;
        for (String part:new String[]{"top_m017_ew","top_m068_ns","top_m020_nw_notch-se",
                "top_m080_ne_notch-sw","top_m005_sw_notch-ne","top_m065_es_notch-nw"}) {
            g.dispose();
            img=art.get(part);
            g=img.createGraphics();
            if (part.equals("top_m017_ew")) {
                block(grout,0,0,5,32); block(grout,28,0,4,32);
                for(int y=0;y<32;y+=16) {
                    block(grout,4,y,24,2);
                    block(rim,5,y+2,21,2);
                    block(brick,6,y+4,20,11);
                    block(grout,25,y+13,3,3);
                    block(rim,9,y+8,2,2);
                    block(brick,6,y+2,4,3);
                }
            } else if (part.equals("top_m068_ns")) {
                stamp(art.get("face_lower_mid"),0,12,32,20,0,12);
                block(grout,0,10,32,2);
                block(grout,0,0,2,10);
                block(grout,16,0,2,10);
                block(rim,2,1,14,2); block(rim,18,1,14,2);
                block(brick,2,3,14,6); block(brick,18,3,14,6);
                block(grout,0,30,32,2);
            } else {
                block(grout,1,1,30,30); block(brick,3,3,26,26);
                block(rim,3,3,26,2); block(rim,3,5,2,22);
                block(grout,8,8,16,16); block(rim,10,10,12,12);
            }
        }
        sprite("niche",32,50);
        block(grout,0,2,32,48); block(rim,2,0,28,48); block(brick,2,2,28,44);
        block(grout,4,4,24,40);
        block(rim,0,44,32,2);
        sprite("socket",26,26);
        block(grout,0,4,26,18); block(grout,4,0,18,26);
        block(rim,2,5,22,14); block(brick,2,7,22,13);
        block(brick,5,2,16,21); block(grout,6,6,14,14);
        BufferedImage column=load("props/sheets/pillar_still");
        prop("pillar","pillar_still",20,8-offset,24,56);
        int light=theme.equals("forest")?0xb5b18a:0x9892ab;
        int dark=theme.equals("forest")?0x4a483c:0x39354b;
        for(int y:new int[]{10,41}) {
            block(dark,3,y,18,4); block(light,4,y,16,2);
        }
        if (castle) {
            for(int y:new int[]{12,43}) block(0xb28342,4,y,16,2);
            for(int x:new int[]{7,13}) block(0x706882,x,16,2,22);
        }
        if (theme.equals("forest")) {
            for (int i=0;i<2;i++) {
                sprite("broken"+i,24,36+i*8);
                stamp(column,20,24-i*8,24,36+i*8,0,0);
                for (int k=0;k<6;k++) {
                    int y=(k*7+i*2)%5;
                    block(dark,k*4,y,4,6); block(light,k*4,y,4,3);
                }
                ivy(1+i,0,6,23,12);
            }
        }
        // Twin leaves, tiled jambs and an unobstructed 36 px opening for the 72 unit gate.
        String file=castle?"portcullis_raise":theme.equals("forest")?"door_wood_open":"door_iron_open";
        BufferedImage door=load("props/sheets/"+file);
        int sx=castle?16:22,sy=castle?0:4;
        for (int open=0;open<=1;open++) {
            sprite(open==0?"gate":"passage",48,32);
            block(0x15141f,4,0,40,32);
            for (int i=0;i<2;i++) {
                stamp(door,sx,sy+40,6,24,i*42,8);
                for (int k=0;k<3;k++) stamp(door,sx+k*10,sy,10,8,k*10,0);
                stamp(door,sx+14,sy,18,8,30,0);
                if (open==0) stamp(door,sx+6,sy+40,18,24,6+18*i,8);
            }
            block(dark,0,7,48,2);
            if(open==0) {
                block(0x231e2b,23,9,2,23);
                for(int k:new int[]{19,27})block(0xe8b04c,k,20,2,4);
            } else {
                for(int k=0;k<4;k++) {
                    block(dark,6,27-k*4,36,3);
                    block(light,6,29-k*4,36,1);
                }
            }
        }
        sprite("pilaster",24,32);
        stamp(column,20,8-offset,24,14,0,0);
        stamp(column,20,46-offset,24,18,0,14);
        block(dark,3,14,18,4); block(light,5,14,14,2);
        block(grout,0,0,24,10); block(rim,2,1,20,7); block(brick,3,3,18,5);
        block(grout,8,3,8,4);
        prop("altar","altar_pulse",10,28-offset,44,36);
    }

    static final int[] GREENS={0x152c29,0x21422d,0x386034,0x5e8038,0x91aa43};
    static void leaf(int x,int y,int c) {
        block(GREENS[c],x-2,y,6,4); block(GREENS[c],x,y-2,2,8);
        block(GREENS[c+1],x-2,y,4,2);
    }

    static void ivy(int seed, int x, int y, int width, int length) {
        Random random=new Random(seed);
        for (int n=3;n<width-1;n+=5) {
            int dx=x+n,h=random.nextInt(length-4)+4;
            for (int j=0;j<h;j+=2) {
                block(GREENS[0],dx,y+j,2,4);
                if (j%4==0) leaf(dx+random.nextInt(5)-2,y+j,1+random.nextInt(3));
                dx+=random.nextInt(3)-1;
            }
        }
    }

    static void forest() throws IOException {
        prop("rocks","rubble_still",18,38,28,22);
        prop("mushroom","woodland_mushroom_still",24,42,16,18);
        prop("shard","grove_crystal_still",24,40,16,20);
        for (int i=0;i<3;i++) {
            sprite("ivy"+i,32,32); ivy(20+i,0,4,32,18+i*5);
            sprite("fern"+i,32,24);
            Random r=new Random(81+i);
            for (int j=0;j<20;j++) {
                int x=r.nextInt(24)+4,y=17-r.nextInt(8);
                leaf(x,y,1+r.nextInt(3));
                block(GREENS[3],x,y-6,2,6);
                if(j%5==1) block(i==1?0xf9cb65:0xc2dfa1,x,y-6,2,2);
            }
            sprite("tree"+i,74,78);
            // Branching roots fan out from a trunk whose base sits in the side wall.
            for(int j=0;j<5;j++) {
                int x=13,y=18;
                for(int k=0;k<23;k++) {
                    int w=12-k/2;
                    block(0x28252a,x,y,w,w+2);
                    block(0x59402b,x+1,y,w-1,w);
                    block(0x906438,x+1,y,w-1,2);
                    x+=r.nextInt(3)+(j>1?1:0);
                    y+=r.nextInt(3)+(j<3?1:0);
                }
            }
            for(int j=0;j<85;j++) {
                int x=4+r.nextInt(54),y=8+r.nextInt(44);
                if(x+y>66) continue;
                block(GREENS[0],x-6,y-2,16,12);
                block(GREENS[1],x-4,y-4,12,12);
            }
            for(int j=0;j<145;j++) {
                int x=r.nextInt(53),y=3+r.nextInt(45);
                if(x+y<64) leaf(x,y,1+r.nextInt(3));
            }
        }
        sprite("fallen",32,32);
        stamp(load("environment/tiles/wall_top_m000_nesw"),0,0,32,32,0,0);
        stamp(art.get("rocks"),0,0,28,22,0,6);
        ivy(5,0,4,32,18);
        seal(0x9aa668, false);
        glow(0xbde969);
    }

    static void seal(int color, boolean crypt) {
        sprite("seal",128,128);
        for(int x=0;x<128;x+=2) for(int y=0;y<128;y+=2) {
            double r=Math.hypot(x-63,y-63);
            double a=Math.atan2(y-63,x-63);
            int band=(int)(r/2);
            if (band==30||band==25||band==19 || (r>41&&r<60&&Math.cos(a*12)>.95)) {
                g.setColor(new Color(0x6a111520,true));g.fillRect(x,y+2,2,2);
                g.setColor(new Color(color | 0x99000000,true));g.fillRect(x,y,2,2);
            }
        }
        for(int i=0;i<12;i++) {
            double a=i*Math.PI/6;
            int x=62+(int)Math.round(45*Math.cos(a)),y=62+(int)Math.round(45*Math.sin(a));
            block(color,x-3,y-3,10,10);block(0x313442,x-1,y-1,6,6);
            if (crypt) block(color,x+1,y-5,2,9);
            else block(0xc2c772,x+1,y+1,2,2);
        }
    }

    static void glow(int color) {
        sprite("light",96,96);
        for (int x=0;x<96;x+=2) for(int y=0;y<96;y+=2) {
            double t=Math.max(0,1-Math.hypot(x-47,y-47)/48);
            g.setColor(new Color(color|((int)(t*t*132)<<24),true));
            g.fillRect(x,y,2,2);
        }
    }

    static void crypt() throws IOException {
        prop("bones","bones_still",14,40,36,20);
        prop("brazier","brazier_flicker",18,8,28,52);
        sprite("blight",32,32);
        BufferedImage rot=load("environment/tiles/water_m000_nesw_f0");
        Random r=new Random(429);
        for(int i=0;i<130;i++) {
            int x=r.nextInt(32), y=r.nextInt(32);
            int color=rot.getRGB(x,y);
            if((color>>>24)>0) {
                g.setColor(new Color(12,66,64,142)); g.fillRect(x-2,y-2,6,4);
                g.setColor(new Color(color&0xffffff | 0x66000000,true)); g.fillRect(x,y,3,2);
            }
        }
        for(int j=0;j<12;j++)block(0x67998c,r.nextInt(32),r.nextInt(32),2,2);
        sprite("sarcophagus",32,48);
        block(0x191b30,0,3,32,45); block(0x494657,2,2,28,42);
        block(0x817c88,4,0,24,40); block(0x353149,6,2,20,36);
        BufferedImage tomb=load("creatures/sheets/royal_sarcophagus_down_idle");
        stamp(tomb,34,30,18,22,7,5);
        stamp(tomb,36,52,14,10,9,26);
        for(int x:new int[]{2,26}) for(int y:new int[]{4,34}) block(0xb48e53,x,y,4,4);
        sprite("stone",22,28);
        block(0x1d1b32,0,22,22,6); block(0x48475c,2,4,18,19);
        block(0x767380,4,0,14,21); block(0xa6a0a6,4,0,14,2);
        block(0x343448,10,4,2,12); block(0x343448,6,7,10,2);
        block(0x595766,2,21,18,3);
        seal(0x76afa4, true);
        glow(0x4afad8);
    }

    static void castle() throws IOException {
        prop("banner","banner_still",18,28,28,36);
        prop("torch","torch_deco_flicker",26,20,12,44);
        prop("rack","weaponrack_still",10,26,44,38);
        prop("books","bookshelf_still",14,14,36,50);
        prop("shield","shield_deco_still",20,42,24,22);
        prop("brazier","brazier_flicker",18,12,28,52);
        for(int i=0;i<4;i++) {
            sprite("rug"+i,32,32);
            block(0x771f36,0,0,32,32);
            for(int y=0;y<32;y+=4) block(0x722038,(y*3)%28,y,6,2);
            if(i==0) {
                block(0x361c32,0,0,2,32);
                block(0xa16a3b,2,0,2,32);
                block(0x50162b,4,0,6,32);
                block(0xb68049,10,0,1,32);
                for(int y=0;y<32;y+=8) {
                    block(0xc8934b,6,y+2,2,6);
                    block(0xe4b165,5,y+4,4,2);
                }
            }
            if(i==3) {
                for(int x=0;x<32;x++)for(int y=0;y<32;y++)img.setRGB(x,y,art.get("rug0").getRGB(31-x,y));
            }
            if(i==2) for(int j=0;j<15;j++) {
                int x=14-Math.abs(7-j)*2;
                for(int k:new int[]{-1,1}) block(0xb67948,15+x*k,1+j*2,2,2);
            }
        }
        sprite("crest",48,32);
        for(int i=0;i<3;i++) {
            int x=4+i*14;
            for(int j=0;j<6;j++) block(0xe1ad54,x+j,4+j*2,12-j*2,2);
            block(0xffda73,x+4,1,4,4);
        }
        block(0xc48137,9,15,30,7); block(0xffda73,9,24,30,2);
        block(0x9d2938,22,16,4,5);
        for (int x:new int[]{9,23,37}) for(int j=0;j<12;j++) {
            int q=1+j/3;
            block(0xdf9e45,x-q,5+j,q*2,1);
        }
        block(0xffda73,9,16,30,2);
        glow(0xff9134);
    }

    public static void main(String[] args) throws IOException {
        Files.createDirectories(OUT);
        Path root=Path.of(args.length==0?"../..":args[0]);
        source=root.resolve("voxel-dungeon-pack-full-1.2");
        common();
        masonry("castle"); castle(); pack("castle",384);
        source=root.resolve("voxel-crypt-pack-full-1.1");
        masonry("crypt"); crypt(); pack("crypt",384);
        source=root.resolve("voxel-forest-pack-full-1.1");
        masonry("forest"); forest(); pack("forest",384);
    }
}
