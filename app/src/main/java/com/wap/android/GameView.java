package com.wap.android;
import android.content.Context; import android.graphics.Canvas; import android.view.MotionEvent; import android.view.SurfaceHolder; import android.view.SurfaceView;
import com.wap.render.LiteApp;
/** Bucle principal: simula a 60 ticks fijos por segundo y dibuja lo que alcance (Android 2.3: sin aceleración gráfica). */
final class GameView extends SurfaceView implements SurfaceHolder.Callback, Runnable {
    final LiteApp app; final Runnable onQuit; private final AndroidGfx gfx = new AndroidGfx(); private Thread th; private volatile boolean run;
    GameView(Context c, LiteApp a, Runnable onQuit) { super(c); app = a; this.onQuit = onQuit; getHolder().addCallback(this); setFocusable(true); setFocusableInTouchMode(true); }
    @Override public void surfaceCreated(SurfaceHolder h) { run = true; th = new Thread(this, "juego"); th.start(); }
    @Override public void surfaceChanged(SurfaceHolder h, int f, int w, int hh) { }
    @Override public void surfaceDestroyed(SurfaceHolder h) { run = false; synchronized (app) { app.pauseNow(); } try { if (th != null) th.join(800); } catch (InterruptedException e) { Thread.currentThread().interrupt(); } }
    @Override public void run() {
        final long step = 16666667L; long last = System.nanoTime(), acc = 0;
        SurfaceHolder h = getHolder();
        while (run) {
            long now = System.nanoTime(); acc += Math.min(now - last, 100000000L); last = now;
            Canvas c = null;
            try {
                c = h.lockCanvas();
                if (c == null) { try { Thread.sleep(16); } catch (InterruptedException e) { return; } continue; }
                synchronized (app) {
                    int n = 0;
                    while (acc >= step && n++ < 4) { app.tick(); acc -= step; } // si el teléfono no alcanza, el juego va más lento en vez de saltar
                    if (acc > step * 4) acc = 0;
                    gfx.begin(c, c.getWidth(), c.getHeight()); app.draw(gfx);
                    if (app.quit) { run = false; post(onQuit); }
                }
            } finally { if (c != null) try { h.unlockCanvasAndPost(c); } catch (IllegalStateException e) { } }
        }
    }
    @Override public boolean onTouchEvent(MotionEvent e) {
        if (e.getAction() == MotionEvent.ACTION_DOWN) synchronized (app) { app.tap(e.getX(), e.getY()); }
        return true;
    }
}
