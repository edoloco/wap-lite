package com.wap.android;
import android.app.Activity; import android.content.SharedPreferences; import android.os.Build; import android.os.Bundle; import android.view.KeyEvent; import android.view.Window; import android.view.WindowManager;
import com.wap.render.LiteApp; import com.wap.render.Store;
/** WAP Lite: pantalla completa vertical y teclado físico. Sin red. */
public class MainActivity extends Activity {
    private LiteApp app; private Sounds snd; private GameView view;
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        // si la app se cae, guarda el error para mostrarlo la próxima vez
        final java.io.File crash = new java.io.File(getFilesDir(), "ultimo_error.txt");
        final Thread.UncaughtExceptionHandler prev = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() { public void uncaughtException(Thread th, Throwable ex) {
            try { java.io.PrintWriter w = new java.io.PrintWriter(new java.io.FileWriter(crash));
                w.println("WAP Lite · Android " + Build.VERSION.RELEASE + " · " + Build.MODEL + " · hilo " + th.getName());
                w.println("memoria: " + Runtime.getRuntime().totalMemory() / 1048576 + " de " + Runtime.getRuntime().maxMemory() / 1048576 + " MB");
                ex.printStackTrace(w); w.close(); } catch (Throwable e) { }
            if (prev != null) prev.uncaughtException(th, ex);
        } });
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        final SharedPreferences p = getSharedPreferences("waplite", MODE_PRIVATE);
        snd = new Sounds(this);
        app = new LiteApp(new Store() {
            public String get(String k, String d) { return p.getString(k, d); }
            public void put(String k, String v) { p.edit().putString(k, v).commit(); }
        }, snd);
        app.seed((int) System.nanoTime());
        try { java.io.InputStream in = getAssets().open("personaje.txt"); com.wap.render.Pieces.load(new String(readAll(in), "UTF-8")); in.close(); } catch (java.io.IOException e) { /* personaje de siempre */ }
        view = new GameView(this, app, new Runnable() { public void run() { finish(); } }); setContentView(view); view.requestFocus();
        if (crash.exists()) {
            String txt = ""; try { java.io.FileInputStream in = new java.io.FileInputStream(crash); txt = new String(readAll(in), "UTF-8"); in.close(); } catch (Exception e) { }
            crash.delete();
            android.widget.TextView tv = new android.widget.TextView(this); tv.setText(txt); tv.setTextSize(10); tv.setPadding(10, 10, 10, 10);
            android.widget.ScrollView sv = new android.widget.ScrollView(this); sv.addView(tv);
            new android.app.AlertDialog.Builder(this).setTitle("La última vez WAP Lite se cerró por un error").setView(sv).setPositiveButton("Cerrar", null).show();
        }
    }
    @Override protected void onPause() { super.onPause(); synchronized (app) { app.pauseNow(); app.clearKeys(); } }
    @Override protected void onDestroy() { super.onDestroy(); snd.release(); }
    private boolean handle(int code, KeyEvent e, boolean down) {
        if (code == KeyEvent.KEYCODE_BACK) { if (down && e.getRepeatCount() == 0) synchronized (app) { app.back(); if (app.quit) finish(); } return true; }
        if (code == KeyEvent.KEYCODE_VOLUME_UP || code == KeyEvent.KEYCODE_VOLUME_DOWN || code == KeyEvent.KEYCODE_HOME || code == KeyEvent.KEYCODE_POWER) return false; // el volumen sigue funcionando
        synchronized (app) {
            if (down && e.getRepeatCount() == 0 && app.isPauseKey(code) && !app.waitingKey()) app.pauseKey();
            if (down && e.getRepeatCount() > 0) return true; // el teclado repite la tecla mantenida: se ignora
            app.key(code, down);
        }
        return true;
    }
    @Override public boolean onKeyDown(int code, KeyEvent e) { return handle(code, e, true) || super.onKeyDown(code, e); }
    @Override public boolean onKeyUp(int code, KeyEvent e) { return handle(code, e, false) || super.onKeyUp(code, e); }
    static byte[] readAll(java.io.InputStream in) throws java.io.IOException {
        java.io.ByteArrayOutputStream o = new java.io.ByteArrayOutputStream(); byte[] b = new byte[8192]; int n;
        while ((n = in.read(b)) > 0) o.write(b, 0, n); return o.toByteArray();
    }
}
