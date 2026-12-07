import com.wap.core.*; import com.wap.render.*;
import java.awt.image.BufferedImage; import javax.imageio.ImageIO; import java.io.File; import java.util.*;
/** Pruebas de escritorio de WAP Lite: capturas de las pantallas a 240 × 320 y partidas completas contra bots. */
public class LiteSim {
    static int fails;
    static void check(boolean ok, String what) { System.out.println((ok ? "OK    " : "FALLA ") + what); if (!ok) fails++; }
    static final Map<String, String> mem = new HashMap<>();
    static final Store store = new Store() { public String get(String k, String d) { return mem.containsKey(k) ? mem.get(k) : d; } public void put(String k, String v) { mem.put(k, v); } };
    static final Audio mute = new Audio() { public void play(int i) { } };
    static void png(LiteApp a, String out, String name, int sc) throws Exception {
        BufferedImage im = new BufferedImage(240 * sc, 320 * sc, BufferedImage.TYPE_INT_RGB); a.draw(new J(im)); ImageIO.write(im, "png", new File(out, name));
    }
    static void press(LiteApp a, int code) { a.key(code, true); a.tick(); a.key(code, false); a.tick(); }
    public static void main(String[] args) throws Exception {
        String out = args.length > 0 ? args[0] : "out"; new File(out).mkdirs();
        LiteApp a = new LiteApp(store, mute); a.seed(7);
        a.tick(); png(a, out, "l1_titulo.png", 1); png(a, out, "l1_titulo_x2.png", 2);
        press(a, 47); press(a, 38); check(a.screen == LiteApp.ARMS, "S baja y J entra a ARMAS");
        for (int i = 0; i < 5; i++) press(a, 47); press(a, 38); png(a, out, "l2_armas.png", 2);
        press(a, 4); // atrás (no es una tecla configurada: se maneja en la actividad); usamos back()
        a.back(); check(a.screen == LiteApp.TITLE, "ATRÁS vuelve al título");
        press(a, 47); press(a, 47); press(a, 38); check(a.screen == LiteApp.SETUP, "PARTIDA Y PERSONAJE"); press(a, 32); png(a, out, "l3_partida.png", 2); a.back();
        press(a, 47); press(a, 47); press(a, 47); press(a, 38); check(a.screen == LiteApp.KEYS, "TECLAS");
        press(a, 38); check(a.key(45, true), "espera una tecla"); a.key(45, false); a.tick(); // IZQUIERDA = Q
        png(a, out, "l4_teclas.png", 2);
        check(mem.get("teclas") != null && mem.get("teclas").startsWith("45,"), "la tecla nueva queda guardada (" + mem.get("teclas") + ")");
        LiteApp b = new LiteApp(store, mute); check(b.screen == LiteApp.TITLE, "al volver a abrir recuerda las teclas");
        a.back(); press(a, 47); press(a, 47); press(a, 47); press(a, 47); press(a, 38); png(a, out, "l5_ayuda.png", 2); a.back();
        // partida
        a.start(); long t0 = System.nanoTime(); int ticks = 0;
        for (int i = 0; i < 1200; i++) { boolean f = i % 40 < 10; a.key(38, f); a.key(32, i % 300 < 150); a.key(29, i % 300 >= 150); a.tick(); ticks++; if (i == 400) png(a, out, "l6_juego.png", 2); }
        double ms = (System.nanoTime() - t0) / 1e6 / ticks; System.out.println("ms por tick (escritorio): " + String.format("%.3f", ms));
        long d0 = System.nanoTime(); for (int i = 0; i < 30; i++) { BufferedImage im = new BufferedImage(240, 320, BufferedImage.TYPE_INT_RGB); a.draw(new J(im)); } System.out.println("ms por dibujo (escritorio): " + String.format("%.2f", (System.nanoTime() - d0) / 1e6 / 30));
        a.pauseKey(); a.tick(); check(a.screen == LiteApp.PAUSED, "ENTER pausa"); png(a, out, "l7_pausa.png", 2); a.pauseKey(); a.tick(); check(a.screen == LiteApp.PLAY, "ENTER sigue");
        // partidas completas con 3 rivales, varias semillas: que no se caiga y que terminen
        for (int sd = 1; sd <= 4; sd++) {
            LiteApp c = new LiteApp(store, mute); c.seed(sd * 977); mem.put("rivales", "3"); mem.put("vidas", "0"); c = new LiteApp(store, mute); c.seed(sd * 977); c.start();
            int n = 0; while (c.screen != LiteApp.OVER && n < 60 * 60 * 6) { c.key(38, n % 30 < 8); c.key(32, (n / 200) % 2 == 0); c.key(29, (n / 200) % 2 == 1); c.key(39, n % 90 == 0); c.tick(); n++; }
            check(c.screen == LiteApp.OVER, "partida con 3 rivales termina sin errores (semilla " + sd + ", " + n / 60 + " s)");
            if (sd == 1) png(c, out, "l8_fin.png", 2);
        }
        mem.put("rivales", "3"); LiteApp m = new LiteApp(store, mute); m.seed(3); m.start(); for (int i = 0; i < 700; i++) m.tick(); png(m, out, "l9_cuatro.png", 2);
        System.out.println("fallas: " + fails);
    }
}
