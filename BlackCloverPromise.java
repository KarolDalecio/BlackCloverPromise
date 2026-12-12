import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;

public class BlackCloverPromise extends JPanel {
    static final double PERIOD = 24.0, TAU = Math.PI * 2;
    final BufferedImage scene, frame, art;
    final int w,h;
    final java.util.List<double[]> lights = new ArrayList<>();
    int style=2; boolean paused=false; double time=0; long last=System.nanoTime();
    BlackCloverPromise() throws Exception {
        scene=ImageIO.read(Path.of("assets/scene.png").toFile()); w=scene.getWidth(); h=scene.getHeight();
        frame=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB); art=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);
        Random r=new Random(42);
        for(String line:Files.readAllLines(Path.of("assets/fireflies.txt"))) { String[] s=line.trim().split(" +"); if(s.length==3) lights.add(new double[]{Double.parseDouble(s[0]),Double.parseDouble(s[1]),Double.parseDouble(s[2]),r.nextDouble()*TAU}); }
        for(int i=0;i<35;i++) lights.add(new double[]{r.nextDouble()*w,r.nextDouble()*h,1+r.nextDouble()*3,r.nextDouble()*TAU});
        setPreferredSize(new Dimension(w,h)); setBackground(Color.BLACK);
    }
    void render(double t) {
        Graphics2D g=frame.createGraphics(); g.drawImage(scene,0,0,null);
        double shift=10*Math.sin(TAU*t/PERIOD);
        for(int y=0;y<(int)(h*.36);y++) for(int x=(int)(w*.19);x<(int)(w*.80);x++) {
            double edge=Math.min(1,Math.min((x-w*.19)/45,(w*.80-x)/45));
            double fade=Math.min(1,Math.max(0,(h*.36-y)/65));

            if(x>w*.62 && y>h*.20) fade*=Math.max(0,1-(y-h*.20)/25);
            int sx=Math.max(0,Math.min(w-1,(int)Math.round(x+shift*edge*fade)));
            frame.setRGB(x,y,scene.getRGB(sx,y));
        }
        for(double[] p:lights) {
            double a=TAU*t/PERIOD+p[3]; float x=(float)(p[0]+9*Math.sin(a)), y=(float)(p[1]+7*Math.cos(2*a));
            float pulse=(float)(.32+.68*(.5+.5*Math.sin(3*a))); float radius=(float)(p[2]*1.8+5);
            g.setPaint(new RadialGradientPaint(x,y,radius,new float[]{0,.25f,1},new Color[]{new Color(255,255,220,(int)(255*pulse)),new Color(255,240,130,(int)(150*pulse)),new Color(255,220,100,0)}));
            g.fillOval((int)(x-radius),(int)(y-radius),(int)(2*radius+1),(int)(2*radius+1));
        } g.dispose();
        Graphics2D q=art.createGraphics(); q.setColor(Color.BLACK); q.fillRect(0,0,w,h); q.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        if(style==1) {

            String chars=".:oO8#%@";
            int cw=4, ch=6;
            q.setFont(new Font(Font.MONOSPACED,Font.PLAIN,7));
            q.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            for(int y=0;y<h;y+=ch) for(int x=0;x<w;x+=cw) {
                Color c=new Color(frame.getRGB(Math.min(w-1,x+2),Math.min(h-1,y+3)));
                int r=lift(c.getRed()), green=lift(c.getGreen()), blue=lift(c.getBlue());
                int lum=(c.getRed()*3+c.getGreen()*6+c.getBlue())/10;
                int index=Math.min(chars.length()-1,2+lum*6/256);
                q.setColor(new Color(r*2/5,green*2/5,blue*2/5));
                q.fillRect(x,y,cw,ch);
                q.setColor(new Color(r,green,blue));
                q.drawString(chars.substring(index,index+1),x,y+5);
            }
        } else if(style==2) {
            for(int y=0;y<h;y+=4) for(int x=0;x<w;x+=4) { Color c=new Color(frame.getRGB(x,y)); q.setColor(c); q.fillOval(x,y,4,4); }
        } else {
            Random r=new Random(77); for(int y=0;y<h;y++) for(int x=0;x<w;x++) { int c=frame.getRGB(x,y); double k=.55+r.nextDouble()*.85; int rr=Math.min(255,(int)(((c>>16)&255)*k)),gg=Math.min(255,(int)(((c>>8)&255)*k)),bb=Math.min(255,(int)((c&255)*k)); art.setRGB(x,y,(rr<<16)|(gg<<8)|bb); }
        } q.dispose();
    }
    static int lift(int v) { return Math.min(255,(int)(255*Math.pow(v/255.0,.78)*1.12+5)); }
    protected void paintComponent(Graphics g) { super.paintComponent(g); double s=Math.min(getWidth()/(double)w,getHeight()/(double)h); int a=(int)(w*s),b=(int)(h*s); g.drawImage(art,(getWidth()-a)/2,(getHeight()-b)/2,a,b,null); }
    void bind(String key,Runnable action) { getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key),key); getActionMap().put(key,new AbstractAction(){public void actionPerformed(ActionEvent e){action.run();}}); }
    void save() { try { ImageIO.write(art,"png",Path.of("preview-"+style+".png").toFile()); } catch(Exception e){e.printStackTrace();} }
    public static void main(String[] args) throws Exception {
        BlackCloverPromise p=new BlackCloverPromise();
        if(args.length>0 && args[0].equals("--preview")){for(int i=1;i<=3;i++){p.style=i;p.render(0);p.save();}return;}
        SwingUtilities.invokeLater(()->{ JFrame f=new JFrame("Black Clover | The Promise"); f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); f.add(p); f.pack(); f.setLocationRelativeTo(null);
            for(int i=1;i<=3;i++){final int n=i;p.bind("pressed "+i,()->{p.style=n;p.render(p.time);p.repaint();});} p.bind("SPACE",()->p.paused=!p.paused);p.bind("S",p::save);
            new javax.swing.Timer(50,e->{long now=System.nanoTime();if(!p.paused){p.time=(p.time+(now-p.last)/1e9)%PERIOD;p.render(p.time);p.repaint();}p.last=now;}).start();p.render(0);f.setVisible(true); });
    }
}
