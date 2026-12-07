package com.wap.render;
/** Un Gfx que dice medir w × h: así el Renderer dibuja el mundo dentro de una capa chica de pixel art. */
final class Sized implements Gfx {
    final Gfx g; int w, h;
    Sized(Gfx g, int w, int h) { this.g = g; this.w = w; this.h = h; }
    public int w() { return w; }
    public int h() { return h; }
    public void save() { g.save(); }
    public void restore() { g.restore(); }
    public void translate(float x, float y) { g.translate(x, y); }
    public void rotate(float r) { g.rotate(r); }
    public void scale(float x, float y) { g.scale(x, y); }
    public void clear(int c) { g.clear(c); }
    public void glow(float x, float y, float r, int c) { g.glow(x, y, r, c); }
    public void additive(boolean on) { g.additive(on); }
    public void beginPixels(int a, int b) { g.beginPixels(a, b); }
    public void endPixels(float x, float y, int s) { g.endPixels(x, y, s); }
    public void poly(float[] p, int f, int s, float sw) { g.poly(p, f, s, sw); }
    public void shape(float[][] p, int f, boolean eo, int s, float sw) { g.shape(p, f, eo, s, sw); }
    public void grad(float[] p, int c0, int c1, float x0, float x1, int s, float sw) { g.grad(p, c0, c1, x0, x1, s, sw); }
    public void circle(float x, float y, float r, int f, int s, float sw) { g.circle(x, y, r, f, s, sw); }
    public void line(float a, float b, float c, float d, int k, float w) { g.line(a, b, c, d, k, w); }
    public void rect(float x, float y, float a, float b, int c) { g.rect(x, y, a, b, c); }
    public void rrect(float x, float y, float a, float b, float r, int f, int s, float sw) { g.rrect(x, y, a, b, r, f, s, sw); }
    public void text(String s, float x, float y, float size, int c, int align) { g.text(s, x, y, size, c, align); }
    public float textW(String s, float size) { return g.textW(s, size); }
    public void tile(int id, int[] px, int size, boolean ch, float x, float y) { g.tile(id, px, size, ch, x, y); }
}
