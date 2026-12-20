import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;

/** Offline pixel art for the interface. Run with JDK 21 from the project root. */
public class BuildUi {
    static final Path OUT = Path.of("assets/ui95");
    static final Map<String,BufferedImage> art = new LinkedHashMap<>();
    static final int INK=0x070e18, STONE=0x172431, GOLD=0xd49b53, LIGHT=0xffda86, BRONZE=0x775031,
        JADE=0x35d7b6, ICE=0xabfff1, STEEL=0x728a9b, WHITE=0xf5ebca;
    static BufferedImage img;
    static Graphics2D g;

    static void sprite(String key, int w, int h) {
        if (g!=null) g.dispose();
        img=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);
        g=img.createGraphics();
        art.put(key,img);
    }

    static void rect(int color,int x,int y,int w,int h) {
        g.setColor(new Color(color));
        g.fillRect(x,y,w,h);
    }

    static void jewel(int x,int y,int size,int color) {
        for(int i=-size;i<=size;i++) {
            int r=size-Math.abs(i);
            rect(color,x-r,y+i,2*r+1,1);
        }
    }

    static void frame(String key,boolean active,boolean pressed) {
        sprite(key,32,32);
        int[] colors={INK,active?JADE:BRONZE,active?0x17736b:0x49382f,INK,
            pressed?0x123335:active?0x195455:0x263542,pressed?0x0b282f:active?0x113d42:STONE};
        for(int i=0;i<colors.length;i++) {
            int cut=Math.max(1,5-i);
            for(int y=i;y<32-i;y++) {
                int x=i+Math.max(0,cut-Math.min(y-i,31-i-y));
                rect(colors[i],x,y,32-2*x,1);
            }
        }
        rect(active?ICE:GOLD,6,1,20,1);
        rect(pressed?INK:active?0x388377:0x425160,6,4,20,1);
        rect(0x0a141e,6,27,20,2);
        for(int a:new int[]{0,1}) for(int b:new int[]{0,1}) {
            int x=a==0?4:27,y=b==0?4:27;
            jewel(x,y,2,BRONZE); jewel(x,y,1,active?ICE:LIGHT);
        }
    }

    static void dial(String name,int size,boolean active,boolean knob) {
        sprite(name,size,size);
        int r=size/2;
        for(int y=0;y<size;y++) for(int x=0;x<size;x++) {
            int d=(int)(r-Math.hypot(x-r+.5,y-r+.5));
            if(d<=0) continue;
            int color=switch(d) {
                case 1,2 -> INK;
                case 3 -> active?ICE:y<r?LIGHT:GOLD;
                case 4 -> active?JADE:BRONZE;
                case 5,6 -> INK;
                case 7 -> active?0x479c8a:0x455b67;
                default -> active?0x134849:knob?0x253d4d:0x121f2b;
            };
            img.setRGB(x,y,0xff000000|color);
        }
        if(!knob) for(int i=0;i<4;i++) {
            int x=(int)Math.round(r+Math.cos(i*Math.PI/2)*(r-5));
            int y=(int)Math.round(r+Math.sin(i*Math.PI/2)*(r-5));
            jewel(x,y,4,INK); jewel(x,y,3,GOLD); jewel(x,y,2,JADE);
        }
        else { jewel(r,r,6,INK); jewel(r,r,4,JADE); jewel(r,r,2,ICE); }
    }

    static void logo() {
        // Nine bespoke, carved capitals. The chamfers share the UI frame palette.
        Map<Character,String[]> letters = Map.of(
            'R',new String[]{"111111110","011000011","011000011","011000011","011000011","011111110","011011000","011001100","011000110","011000011","111000011"},
            'U',new String[]{"111000111","011000110","011000110","011000110","011000110","011000110","011000110","011000110","011000110","001101100","000111000"},
            'I',new String[]{"1111","0110","0110","0110","0110","0110","0110","0110","0110","0110","1111"},
            'N',new String[]{"111000111","011000110","011100110","011100110","011110110","011011110","011011110","011001110","011001110","011000110","111000110"},
            'B',new String[]{"111111110","011000011","011000011","011000011","011000110","011111100","011000110","011000011","011000011","011000011","111111110"},
            'O',new String[]{"001111100","011000110","110000011","110000011","110000011","110000011","110000011","110000011","110000011","011000110","001111100"},
            'D',new String[]{"111111100","011000110","011000011","011000011","011000011","011000011","011000011","011000011","011000011","011000110","111111100"});
        sprite("logo",184,36);
        for(int pass=0;pass<4;pass++) {
            int cursor=6;
            for(char c:"RUINBOUND".toCharArray()) {
                String[] letter=letters.get(c);
                for(int y=0;y<letter.length;y++) for(int x=0;x<letter[y].length();x++) {
                    if(letter[y].charAt(x)=='0') continue;
                    int a=cursor+x*2,b=4+y*2;
                    if(pass==0)rect(INK,a-2,b-2,6,11);
                    if(pass==1)rect(0x623129,a,b+1,3,5);
                    if(pass==2)rect(0xaa5a2c,a,b,3,4);
                    if(pass==3) {
                        rect(y<2?0xffefb5:y<5?LIGHT:y<8?0xf9bd61:0xe69643,a,b,2,2);
                        if(y==0||letter[y-1].charAt(x)=='0')rect(0xfff5cc,a,b,2,1);
                    }
                }
                if(c=='O'&&pass==3) {jewel(cursor+8,15,4,0x12626c);jewel(cursor+8,14,3,JADE);jewel(cursor+8,13,1,ICE);}
                cursor+=letter[0].length()*2+3;
            }
        }
    }

    static void icons(Path pack) throws IOException {
        for(String name:new String[]{"skull","gear","heart_full","sword","key","star","armor"}) {
            var pic=ImageIO.read(pack.resolve("ui/elements/icon_"+name+".png").toFile());
            sprite(name,pic.getWidth(),pic.getHeight());
            g.drawImage(pic,0,0,null);
        }
        sprite("warden",22,18);
        g.drawImage(ImageIO.read(Path.of("assets/hero/warden/sheets/idle/unarmed.png").toFile()),
            0,0,22,18,29,19,51,37,null);
        sprite("pixel",1,1);rect(0xffffff,0,0,1,1);
        sprite("pause",16,16);
        for(int x:new int[]{3,10}) {rect(GOLD,x,2,4,13);rect(WHITE,x,2,3,11);}
        sprite("book",16,16);
        rect(BRONZE,0,3,16,11);rect(LIGHT,1,2,14,10);rect(BRONZE,7,3,2,10);
        for(int y:new int[]{4,7,10})for(int x:new int[]{2,10})rect(BRONZE,x,y,4,1);
        sprite("gate",16,16);
        rect(BRONZE,1,1,10,14);rect(LIGHT,2,2,8,12);rect(INK,4,3,6,10);
        rect(JADE,6,7,9,2);
        for(int i=0;i<4;i++)rect(ICE,11+i,4+i,1,8-i*2);
        sprite("back",16,16);
        rect(JADE,2,7,12,3);
        for(int i=0;i<6;i++) {rect(ICE,1+i,7-i,2,2);rect(ICE,1+i,8+i,2,2);}
        sprite("play",16,16);
        for(int x=0;x<10;x++)rect(x<3?ICE:JADE,3+x,2+x/2,1,12-x/2*2);
        sprite("crown",20,16);
        for(int i=0;i<3;i++) for(int y=0;y<10;y++) {
            int x=2+i*7;
            rect(y<5?LIGHT:GOLD,x-y/3,2+y,3+2*(y/3),1);
        }
        rect(GOLD,2,10,17,3);rect(LIGHT,2,14,17,1);jewel(10,10,2,JADE);
        for(String n:new String[]{"OPEN_CHEST","SWAP","BOW","STAFF"}) {
            var pic=ImageIO.read(Path.of("art/legacy/ui/"+n+".png").toFile());
            sprite(n,pic.getWidth(),pic.getHeight());g.drawImage(pic,0,0,null);
        }
        art.put("bow",art.remove("BOW"));
        art.put("staff",art.remove("STAFF"));
        for(String name:new String[]{"reinforced-bow","hunter","crossbow"}) {
            sprite(name,20,20);
            int limb=name.equals("hunter")?JADE:LIGHT;
            if(name.equals("crossbow")) {
                for(int i=1;i<17;i++)rect(BRONZE,i,17-i,3,3);
                for(int i=0;i<14;i++)rect(GOLD,4+i,2+i,2,2);
                for(int i=0;i<8;i++){rect(WHITE,4+i,3+i*2,1,2);rect(WHITE,6+i*2,12+i/2,2,1);}
                jewel(15,4,2,WHITE);
            } else {
                for(int i=1;i<18;i++) {
                    int bend=Math.round(5*(float)Math.sin((i-1)*Math.PI/16));
                    rect(STEEL,i,i,1,1);
                    rect(BRONZE,i+bend,i-bend,2,3);
                    rect(limb,i+bend,i-bend,2,1);
                }
                jewel(13,6,2,WHITE);
            }
        }
        for(String name:new String[]{"heavy-sword","spear","cleaver","sabre"}) {
            sprite(name,20,20);
            for(int i=1;i<17;i++)rect(GOLD,i,17-i,2,2);
            if(name.equals("spear")) {
                for(int j=0;j<5;j++)rect(ICE,12+j,3+j,2,2);
                jewel(16,3,3,WHITE);
            } else {
                for(int i=6;i<17;i++) {
                    int bend=name.equals("sabre")?(i-6)*(i-6)/28:0;
                    int width=name.equals("cleaver")?7:name.equals("sabre")?2:4;
                    rect(STEEL,i,17-i+bend,3,width);
                    rect(WHITE,i,16-i+bend,2,2);
                }
                for(int j=0;j<8;j++)rect(GOLD,2+j,9+j,2,2);
                jewel(6,13,1,JADE);
            }
        }
        sprite("gem",12,12);
        jewel(6,6,5,BRONZE);jewel(6,6,4,LIGHT);jewel(6,6,3,INK);jewel(6,6,2,JADE);jewel(6,5,1,ICE);
        sprite("floor",16,16);
        for(int i=0;i<3;i++) {
            rect(i==2?LIGHT:GOLD,2+i*4,11-i*4,6,3);
            rect(BRONZE,2+i*4,14-i*4,6,1);
        }
    }

    static void pack() throws IOException {
        var page=new BufferedImage(384,384,BufferedImage.TYPE_INT_ARGB);
        Graphics2D pen=page.createGraphics();
        int x=0,y=0,line=0;
        var index=new StringBuilder();
        var sprites=new ArrayList<>(art.entrySet());
        sprites.sort(Comparator.comparingInt(e -> -e.getValue().getHeight()));
        for(var item:sprites) {
            BufferedImage pic=item.getValue();
            int w=pic.getWidth(),h=pic.getHeight();
            if(x+w>384) { x=0;y+=line+2;line=0; }
            pen.drawImage(pic,x,y,null);
            index.append(item.getKey()).append("\n  bounds: ").append(x).append(", ").append(y)
                 .append(", ").append(w).append(", ").append(h).append("\n");
            x+=w+2;line=Math.max(line,h);
        }
        pen.dispose();
        int height=y+line;
        ImageIO.write(page.getSubimage(0,0,384,height),"png",OUT.resolve("interface.png").toFile());
        Files.writeString(OUT.resolve("interface.atlas"),"interface.png\nsize: 384, "+height+
            "\nformat: RGBA8888\nfilter: Nearest, Nearest\nrepeat: none\n"+index);
    }

    public static void main(String[] args) throws IOException {
        Files.createDirectories(OUT);
        frame("stone",false,false);frame("focus",true,false);frame("pressed",true,true);
        dial("disc",72,false,false);dial("held",72,true,false);dial("knob",36,true,true);
        logo();icons(Path.of(args.length==0?"../../voxel-dungeon-pack-full-1.2":args[0]));
        pack();
    }
}
