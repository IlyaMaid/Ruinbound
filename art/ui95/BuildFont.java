import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;

/** Original 5x7 pixel lettering. Each base-32 digit represents a row, top to bottom. */
public class BuildFont {
    static final Map<Character,String> glyphs=new TreeMap<>();
    static void rows(String letters,String data) {
        String[] bits=data.split(" ");
        if(letters.length()!=bits.length)throw new IllegalArgumentException(letters);
        for(int i=0;i<bits.length;i++)glyphs.put(letters.charAt(i),bits[i]);
    }

    public static void main(String[] args) throws Exception {
        rows("ABCDEFGHIJKLMNOPQR",
            "ehhhvhh uhhuhhu fgggggf uhhhhhu vgguggv vgguggg fggnhhf hhhvhhh e44444e 72222ic hikokih ggggggv hrlhhhh hppljhh ehhhhhe uhhuggg ehhhlid uhhukih");
        rows("STUVWXYZ","fgge11u v444444 hhhhhhe hhhhaa4 hhhllla hha4ahh hha4444 v1248gv");
        rows("abcdefghijklmnopqrstuvwxyz",
            "00e1fhf gguhhhu 00fgggf 11fhhhf 00ehvge 68s8888 00fhhhf1e gguhhhh 4044444 20222222c gikokih c44444e 00urlll 00uhhhh 00ehhhe 00uhhhugg 00fhhhf11 00ncggg 00fge1u 88s8886 00hhhhf 00hhha4 00hhlla 00ha4ah 00hhhhf1e 00v248v");
        rows("БГДЁЖЗИЙЛПУФЦЧШЩЪЫЬЭЮЯ",
            "vgguhhu vgggggg 79999vhh a0vgugv lllelll u11e11u hhjlphh a4hjlph f99999h vhhhhhh hhha44o 4ellle4 iiiiiiv1 hhhf111 llllllv llllllv1 o88e99e hhtlllt ggguhhu e11311e illtlli fhhf59h");
        rows("бгдёжзийлпуфцчшщъыьэюя",
            "68guhhe 00vgggg 00799vh a0ehvge 00llell 00u161u 00hjlph a4hjlph 00f999h 00vhhhh 00hhhhf1e 04ellle44 00iiiiv1 00hhf11 00llllv 00llllv1 00o8e9e 00htllt 00gguhu 00e131e 00iltli 00fhf9h");
        String rus="АВЕКМНОРСТХавекмнорстх", latin="ABEKMHOPCTXabekmhopctx";
        for(int i=0;i<rus.length();i++)glyphs.put(rus.charAt(i),glyphs.get(latin.charAt(i)));
        rows("вкмнт","00uhuhu 00ikoki 00hrlhh 00hhvhh 00v4444");
        rows("0123456789","ehjlphe 4c4444e eh1248v u11611u 26aiv22 vggu11u 68guhhe v124888 ehhehhe ehhf12c");
        rows(".,:;/!?+-—·()[]","0000044 00000448 0400040 0400048 11248gg 4444404 eh12404 004v400 000v000 000v000 0004000 2488842 8422248 e88888e e22222e");
        glyphs.put(' ',"0");
        var page=new BufferedImage(128,128,BufferedImage.TYPE_INT_ARGB);
        StringBuilder fnt=new StringBuilder("info face=\"Ruinbound\" size=10 bold=0 italic=0 charset=\"\" unicode=1 stretchH=100 smooth=0 aa=1 padding=0,0,0,0 spacing=1,1\n"+
            "common lineHeight=11 base=8 scaleW=128 scaleH=128 pages=1 packed=0\npage id=0 file=\"runes.png\"\nchars count="+glyphs.size()+"\n");
        int i=0;
        for(var e:glyphs.entrySet()) {
            int x=i%16*8,y=i/16*12;i++;
            String bits=e.getValue();
            int left=4,right=0;
            for(int j=0;j<bits.length();j++) {
                int row=Character.digit(bits.charAt(j),32);
                for(int k=0;k<5;k++) if((row&(16>>k))!=0) {
                    page.setRGB(x+k,y+j,-1);
                    left=Math.min(left,k);right=Math.max(right,k);
                }
            }
            int width=right-left+1;
            fnt.append("char id="+(int)e.getKey()+" x="+(x+left)+" y="+y+" width="+Math.max(0,width)+
                " height="+bits.length()+" xoffset=0 yoffset=1 xadvance="+(width<=0?4:Math.max(3,width+1))+" page=0 chnl=15\n");
        }
        Path out=Path.of("assets/ui95");
        Files.writeString(out.resolve("runes.fnt"),fnt);
        ImageIO.write(page,"png",out.resolve("runes.png").toFile());
    }
}
