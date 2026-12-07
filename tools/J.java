import com.wap.core.*; import com.wap.render.*;
import java.awt.*; import java.awt.geom.*; import java.awt.image.BufferedImage; import java.util.*;
/** Gfx de escritorio (Java2D), para las pruebas y capturas. */
public class J implements Gfx {
        Graphics2D c, main; BufferedImage low; boolean pix; final int W, H; final HashMap<Integer, BufferedImage> tiles = new HashMap<>(); final ArrayDeque<AffineTransform> st = new ArrayDeque<>();
        public J(BufferedImage b) { c = b.createGraphics(); W = b.getWidth(); H = b.getHeight(); c.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); c.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON); }
        float sw(float w){return pix&&w<1.5f?0:w;}
        ArrayDeque<Graphics2D> gs=new ArrayDeque<>();ArrayDeque<BufferedImage> ims=new ArrayDeque<>();
        public void beginPixels(int w,int h){BufferedImage im=new BufferedImage(Math.max(1,w),Math.max(1,h),BufferedImage.TYPE_INT_ARGB);gs.push(c);ims.push(im);c=im.createGraphics();pix=true;}
        public void endPixels(float x,float y,int s){BufferedImage im=ims.pop();c.dispose();c=gs.pop();pix=!ims.isEmpty();AffineTransform t=c.getTransform();c.translate(x,y);c.scale(s,s);c.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);c.drawImage(im,0,0,null);c.setTransform(t);}
        public void additive(boolean on){c.setComposite(on?AlphaComposite.getInstance(AlphaComposite.SRC_OVER,.9f):AlphaComposite.SrcOver);}
        public void glow(float x,float y,float r,int k){int a=k>>>24;if(r<=.2f||a==0)return;Color c0=new Color(k&0xFFFFFF|a<<24,true),c1=new Color(k&0xFFFFFF|(a*2/5)<<24,true),c2=new Color(k&0xFFFFFF,true);c.setPaint(new RadialGradientPaint(x,y,r,new float[]{0,.35f,1},new Color[]{c0,c1,c2}));c.fill(new Ellipse2D.Float(x-r,y-r,r*2,r*2));}
        public int w(){return W;} public int h(){return H;}
        public void save(){st.push(c.getTransform());} public void restore(){c.setTransform(st.pop());}
        public void translate(float x,float y){c.translate(x,y);} public void rotate(float r){c.rotate(r);} public void scale(float x,float y){c.scale(x,y);}
        Color col(int a){return new Color(a,true);}
        public void clear(int k){AffineTransform t=c.getTransform();c.setTransform(new AffineTransform());c.setColor(col(k));c.fillRect(0,0,W,H);c.setTransform(t);}
        public void grad(float[] p,int a,int b,float x0,float x1,int s,float sw){Path2D.Float q=new Path2D.Float();q.moveTo(p[0],p[1]);for(int i=2;i<p.length;i+=2)q.lineTo(p[i],p[i+1]);q.closePath();c.setPaint(new GradientPaint(x0,0,col(a),x1,0,col(b)));c.fill(q);c.setPaint(col(s));c.setStroke(new BasicStroke(sw(sw),1,1));c.draw(q);}
        public void poly(float[] p,int f,int s,float sw){Path2D.Float q=new Path2D.Float();q.moveTo(p[0],p[1]);for(int i=2;i<p.length;i+=2)q.lineTo(p[i],p[i+1]);q.closePath();if(f!=0){c.setColor(col(f));c.fill(q);}if(s!=0){c.setColor(col(s));c.setStroke(new BasicStroke(sw(sw),1,1));c.draw(q);}}
        public void shape(float[][] ps,int f,boolean eo,int s,float sw){Path2D.Float q=new Path2D.Float(eo?Path2D.WIND_EVEN_ODD:Path2D.WIND_NON_ZERO);for(float[] p:ps){q.moveTo(p[0],p[1]);for(int i=2;i<p.length;i+=2)q.lineTo(p[i],p[i+1]);q.closePath();}if(f!=0){c.setColor(col(f));c.fill(q);}if(s!=0){c.setColor(col(s));c.setStroke(new BasicStroke(sw(sw),1,1));c.draw(q);}}
        public void circle(float x,float y,float r,int f,int s,float sw){Ellipse2D.Float e=new Ellipse2D.Float(x-r,y-r,r*2,r*2);if(f!=0){c.setColor(col(f));c.fill(e);}if(s!=0){c.setColor(col(s));c.setStroke(new BasicStroke(sw(sw)));c.draw(e);}}
        public void line(float a,float b,float d,float e,int k,float w){c.setColor(col(k));c.setStroke(new BasicStroke(sw(w),1,1));c.draw(new Line2D.Float(a,b,d,e));}
        public void rect(float x,float y,float w,float h,int k){c.setColor(col(k));c.fill(new Rectangle2D.Float(x,y,w,h));}
        public void rrect(float x,float y,float w,float h,float r,int f,int s,float sw){RoundRectangle2D.Float q=new RoundRectangle2D.Float(x,y,w,h,r*2,r*2);if(f!=0){c.setColor(col(f));c.fill(q);}if(s!=0){c.setColor(col(s));c.setStroke(new BasicStroke(sw(sw)));c.draw(q);}}
        public void text(String s,float x,float y,float z,int k,int a){c.setFont(new Font("SansSerif",Font.BOLD,12).deriveFont(z));c.setColor(col(k));float w=c.getFontMetrics().stringWidth(s);c.drawString(s,a==0?x-w/2:a>0?x-w:x,y);}
        public float textW(String s,float z){c.setFont(new Font("SansSerif",Font.BOLD,12).deriveFont(z));return c.getFontMetrics().stringWidth(s);}
        public void tile(int id,int[] px,int S,boolean ch,float x,float y){BufferedImage b=tiles.get(id);if(b==null){b=new BufferedImage(S,S,BufferedImage.TYPE_INT_ARGB);tiles.put(id,b);ch=true;}if(ch)b.setRGB(0,0,S,S,px,0,S);c.setRenderingHint(RenderingHints.KEY_INTERPOLATION,pix?RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR:RenderingHints.VALUE_INTERPOLATION_BILINEAR);c.drawImage(b,(int)x,(int)y,null);}
    }
