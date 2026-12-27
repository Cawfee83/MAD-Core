import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Random;
import javax.imageio.ImageIO;

// Run java tools/Walnut.java from MAD-Core to regenerate the 1:1 UI surface.
class Walnut {
    public static void main(String[] args) throws Exception {
        var out = new BufferedImage(320,256,BufferedImage.TYPE_INT_RGB);
        var random = new Random(83);
        for(int y=0;y<256;y++){
            int grain=random.nextInt(5)-2, streak=0;
            for(int x=0;x<320;x++){
                if(random.nextInt(7)==0) streak=random.nextInt(7)-3;
                int n=grain+streak+random.nextInt(5)-2;
                out.setRGB(x,y,((49+n)<<16)|((32+n)<<8)|(19+n/2));
            }
        }
        var file=new File("src/main/resources/assets/mad_core/textures/gui/walnut.png");
        file.getParentFile().mkdirs();
        ImageIO.write(out,"png",file);
    }
}
