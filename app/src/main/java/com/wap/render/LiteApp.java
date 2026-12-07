package com.wap.render;
import com.wap.core.*;
import java.util.ArrayList;
/**
 * WAP Lite: la versión liviana y vertical de WAP para teléfonos antiguos con teclado (Android 2.3, pantalla de 240 × 320).
 * Sin juego en línea ni actualizaciones. Todo se dibuja en pixel art: la interfaz a 240 px de ancho y el mundo a la mitad, ampliado al doble.
 * Se maneja con teclas configurables (y también tocando la pantalla en los menús).
 */
public final class LiteApp {
    // ---------- Acciones y teclas
    public static final int LEFT = 0, RIGHT = 1, UP = 2, DOWN = 3, FIRE = 4, JUMP = 5, HOOK = 6, PAUSE = 7, NACT = 8;
    static final String[] ACT = {"IZQUIERDA", "DERECHA", "ARRIBA", "ABAJO", "DISPARAR (A)", "SALTAR (B)", "GANCHO (X)", "PAUSA"};
    static final int[] BIT = {Input.LEFT, Input.RIGHT, Input.UP, Input.DOWN, Input.A, Input.B, Input.X, 0};
    /** Teclas de fábrica para un teclado QWERTY: WASD para moverse, J dispara, K salta, L gancho, ENTER pausa (códigos de Android). */
    static final int[] DEF_KEYS = {29, 32, 51, 47, 38, 39, 40, 66};
    final int[] keyOf = new int[NACT];
    /** Teclas apretadas ahora (por código de Android, hasta 256). */
    final boolean[] held = new boolean[256];
    int mask, last;

    // ---------- Colores (los mismos de WAP)
    static final int NAVY = 0xFF1B1F4A, BLUE = 0xFF2E4BA8, SKY = 0xFF5FA8FF, GOLD = 0xFFFFC83D, CREAM = 0xFFFFF4D6, MINT = 0xFF3DDC97, PINK = 0xFFFF6FA0, DEEP = 0xFF101330, RED = 0xFFE0302A, MUTE = 0xFF8A90B8;
    static final int[][] ELEM = {{0xFF5A5F70, 0xFF8A90A3}, {0xFFB5302A, 0xFFF0716A}, {0xFF2456B8, 0xFF6E9CF2}, {0xFF3E8A3A, 0xFF7CCB6A}, {0xFF2499C2, 0xFF7FD8F2}, {0xFFDDE7F2, 0xFFFFFFFF}, {0xFFE8C21E, 0xFFFFEA7A}, {0xFF7A3FC4, 0xFFB98AF2}};
    static final int[] RIVAL_COLORS = {0xFF1266FF, 0xFFE0302A, 0xFF2BAA4A, 0xFFE8B21E, 0xFFB04FD8, 0xFFFF7A1A};
    static final int[] SUITS = {0xFF5E5650, 0xFFE0302A, 0xFF1266FF, 0xFF2BAA4A, 0xFFE8B21E, 0xFFB04FD8, 0xFFFF7A1A, 0xFF23C8C8, 0xFFEDEDED, 0xFF2A2A2A};
    static final String[] LEVELS = {"FÁCIL", "NORMAL", "DIFÍCIL"}; static final float[] SKILL = {.45f, .9f, 1.6f};
    static final int[] LIVES = {1, 3, 5, 10, 20};
    static final String[] DEF = {"GRENADE", "BAZOOKA", "PLASMA CANNON", "PLASMA GUN"};
    static final int SLOTS = Robot.SLOTS;

    // ---------- Pantallas
    public static final int TITLE = 0, PLAY = 1, PAUSED = 2, OVER = 3, ARMS = 4, SETUP = 5, KEYS = 6, HELP = 7;
    public int screen = TITLE;
    final Store st; final Audio au; public final Renderer ren = new Renderer();
    public World w; Bot[] bots; int cd, overT, toastT, seed = 12345; long frames; String toast = ""; String[] names = {"TÚ", "CPU 1"};
    int[] slots = new int[SLOTS]; int rivals = 1, skill = 1, livesIx = 1, suit = 0, hpIx = 1; boolean sound = true;
    static final int[] HP = {50, 100, 200};
    int cur, scroll; /** Teclas: acción que espera su tecla nueva (-1: ninguna). */ int waitKey = -1;
    /** Armas: lugar que se está cambiando (0-3). */ int armSlot = 3;
    float W = 240, H = 320; int s = 1;
    /** Botones tocables de la pantalla actual {x, y, ancho, alto} y su acción. */
    final ArrayList<float[]> hit = new ArrayList<float[]>(); final ArrayList<Runnable> hitDo = new ArrayList<Runnable>();
    public boolean quit; final RobotArt.View heroV = new RobotArt.View();

    public LiteApp(Store st, Audio au) {
        this.st = st; this.au = au;
        for (int i = 0; i < SLOTS; i++) slots[i] = Wpn.index(DEF[i]);
        String k = st.get("teclas", ""); String[] p = k.split(",");
        for (int i = 0; i < NACT; i++) { keyOf[i] = DEF_KEYS[i]; if (p.length == NACT) try { keyOf[i] = Integer.parseInt(p[i].trim()); } catch (NumberFormatException e) { } }
        String a = st.get("armas", ""); String[] q = a.split(",");
        if (q.length == SLOTS) for (int i = 0; i < SLOTS; i++) slots[i] = Wpn.usable(Wpn.index(q[i]));
        rivals = clamp(num(st.get("rivales", "1"), 1), 1, 3); skill = clamp(num(st.get("nivel", "1"), 1), 0, 2); livesIx = clamp(num(st.get("vidas", "1"), 1), 0, LIVES.length - 1);
        suit = clamp(num(st.get("traje", "0"), 0), 0, SUITS.length - 1); hpIx = clamp(num(st.get("energia", "1"), 1), 0, HP.length - 1); sound = !st.get("sonido", "1").equals("0");
        ren.lite = true;
    }
    static int num(String s, int d) { try { return Integer.parseInt(s.trim()); } catch (NumberFormatException e) { return d; } }
    static int clamp(int v, int a, int b) { return Math.max(a, Math.min(b, v)); }
    void save() {
        StringBuilder k = new StringBuilder(); for (int i = 0; i < NACT; i++) { if (i > 0) k.append(','); k.append(keyOf[i]); } st.put("teclas", k.toString());
        StringBuilder a = new StringBuilder(); for (int i = 0; i < SLOTS; i++) { if (i > 0) a.append(','); a.append(Wpn.ALL[slots[i]].name); } st.put("armas", a.toString());
        st.put("rivales", "" + rivals); st.put("nivel", "" + skill); st.put("vidas", "" + livesIx); st.put("traje", "" + suit); st.put("energia", "" + hpIx); st.put("sonido", sound ? "1" : "0");
    }
    public void seed(int s) { seed = s; }
    void play(int id) { if (sound) au.play(id); }

    // ---------- Teclado
    /** Una tecla del teléfono (código de Android). Devuelve true si el juego la usó. */
    public boolean key(int code, boolean down) {
        if (code < 0 || code >= held.length) return false;
        if (down && waitKey >= 0) { // configurando: esta tecla queda para esa acción (si otra acción la tenía, intercambian)
            if (code == 4) { waitKey = -1; return true; } // ATRÁS cancela
            for (int i = 0; i < NACT; i++) if (keyOf[i] == code && i != waitKey) keyOf[i] = keyOf[waitKey];
            keyOf[waitKey] = code; waitKey = -1; save(); play(Audio.PICK); return true;
        }
        held[code] = down; return true;
    }
    /** Botones lógicos ahora: las teclas configuradas, más la cruceta y el centro del trackball si el teléfono los tiene. */
    int read() {
        int m = 0;
        for (int i = 0; i < NACT; i++) if (BIT[i] != 0 && keyOf[i] < held.length && held[keyOf[i]]) m |= BIT[i];
        if (held[21]) m |= Input.LEFT; if (held[22]) m |= Input.RIGHT; if (held[19]) m |= Input.UP; if (held[20]) m |= Input.DOWN; if (held[23]) m |= Input.A;
        return m;
    }
    public void clearKeys() { java.util.Arrays.fill(held, false); }
    public boolean waitingKey() { return waitKey >= 0; }
    boolean pausePressed;
    /** La tecla PAUSA (o ENTER/MENÚ) recién apretada. */
    public void pauseKey() { pausePressed = true; }
    public boolean isPauseKey(int code) { return code == keyOf[PAUSE] || code == 82; }

    // ---------- Partida
    public void start() {
        w = null; bots = null; ren.T = new Terrain(1, 1); System.gc(); // suelta el mapa anterior antes de armar otro: en Android 2.3 no caben dos
        seed = seed * 1103515245 + 12345; Rng r = new Rng(seed ^ 0x5A5A);
        int n = 1 + rivals; Wpn[][] loads = new Wpn[n][SLOTS]; int[] team = new int[n];
        for (int k = 0; k < SLOTS; k++) loads[0][k] = Wpn.ALL[Wpn.usable(slots[k])];
        int[] en = Wpn.enabled(); for (int i = 1; i < n; i++) for (int k = 0; k < SLOTS; k++) loads[i][k] = Wpn.ALL[en[r.i(en.length)]];
        for (int i = 0; i < n; i++) team[i] = i;
        RobotArt.COLOR[0] = SUITS[suit]; int c = 0; for (int i = 1; i < n; i++) { while (RIVAL_COLORS[c % RIVAL_COLORS.length] == SUITS[suit]) c++; RobotArt.COLOR[i] = RIVAL_COLORS[c++ % RIVAL_COLORS.length]; }
        w = new World(seed, LIVES[livesIx], loads, team, null); w.setMaxHp(HP[hpIx]);
        bots = new Bot[n]; for (int i = 1; i < n; i++) bots[i] = new Bot(seed + i, i, SKILL[skill]);
        names = new String[n]; names[0] = "TÚ"; for (int i = 1; i < n; i++) names[i] = "CPU " + i;
        ren.reset(w); ren.names = names; ren.showNames = n > 2; ren.teams = false; ren.feedClear(); ren.lite = true;
        cd = 90; overT = 0; screen = PLAY; mask = last = 0;
    }
    public void pauseNow() { if (screen == PLAY) screen = PAUSED; }
    public void back() {
        play(Audio.MENU);
        switch (screen) {
            case PLAY: screen = PAUSED; cur = 0; break;
            case PAUSED: screen = PLAY; break;
            case TITLE: quit = true; break;
            case KEYS: if (waitKey >= 0) waitKey = -1; else go(TITLE); break;
            default: go(TITLE);
        }
    }
    void go(int sc) { screen = sc; cur = 0; scroll = 0; waitKey = -1; save(); }

    public void tick() {
        frames++;
        int m = read(), press = m & ~last; last = m;
        boolean pz = pausePressed; pausePressed = false;
        if (toastT > 0) toastT--;
        if (screen == PLAY) {
            if (pz) { screen = PAUSED; cur = 0; return; }
            if (cd > 0) { cd--; return; }
            int[] ins = new int[w.robots.length]; ins[0] = m; for (int i = 1; i < ins.length; i++) ins[i] = bots[i] == null ? 0 : bots[i].think(w);
            w.step(ins); ren.tick(w); sounds(); ren.consume(w, true);
            if (w.finished && ++overT > 110) { screen = OVER; cur = 0; }
            return;
        }
        if (pz && screen == PAUSED) { screen = PLAY; return; }
        if (pz && screen == TITLE) { start(); return; }
        nav(press);
    }

    // ---------- Menús
    interface Item { String text(); void act(int dir); }
    Item item(final String t, final Runnable r) { return new Item() { public String text() { return t; } public void act(int d) { if (d == 0) r.run(); } }; }
    Item[] menu() {
        switch (screen) {
            case TITLE: return new Item[]{
                item("JUGAR", new Runnable() { public void run() { start(); } }),
                item("ARMAS", new Runnable() { public void run() { go(ARMS); } }),
                item("PARTIDA Y PERSONAJE", new Runnable() { public void run() { go(SETUP); } }),
                item("TECLAS", new Runnable() { public void run() { go(KEYS); } }),
                item("CÓMO SE JUEGA", new Runnable() { public void run() { go(HELP); } }),
                item("SALIR", new Runnable() { public void run() { quit = true; } })};
            case PAUSED: return new Item[]{
                item("SEGUIR", new Runnable() { public void run() { screen = PLAY; } }),
                item("REINICIAR", new Runnable() { public void run() { start(); } }),
                item("SALIR AL MENÚ", new Runnable() { public void run() { go(TITLE); } })};
            case OVER: return new Item[]{
                item("OTRA VEZ", new Runnable() { public void run() { start(); } }),
                item("MENÚ", new Runnable() { public void run() { go(TITLE); } })};
            case SETUP: return new Item[]{
                cycle("RIVALES", new Val() { public String get() { return "" + rivals; } public void set(int d) { rivals = 1 + Math.floorMod(rivals - 1 + d, 3); } }),
                cycle("DIFICULTAD", new Val() { public String get() { return LEVELS[skill]; } public void set(int d) { skill = Math.floorMod(skill + d, 3); } }),
                cycle("VIDAS", new Val() { public String get() { return "" + LIVES[livesIx]; } public void set(int d) { livesIx = Math.floorMod(livesIx + d, LIVES.length); } }),
                cycle("ENERGÍA", new Val() { public String get() { return "" + HP[hpIx]; } public void set(int d) { hpIx = Math.floorMod(hpIx + d, HP.length); } }),
                cycle("TRAJE", new Val() { public String get() { return "#" + (suit + 1); } public void set(int d) { suit = Math.floorMod(suit + d, SUITS.length); } }),
                cycle("SONIDO", new Val() { public String get() { return sound ? "SÍ" : "NO"; } public void set(int d) { sound = !sound; } }),
                item("LISTO", new Runnable() { public void run() { go(TITLE); } })};
            case KEYS: { Item[] it = new Item[NACT + 2];
                for (int i = 0; i < NACT; i++) { final int k = i; it[i] = new Item() { public String text() { return ACT[k] + ": " + (waitKey == k ? "¿...?" : keyName(keyOf[k])); } public void act(int d) { if (d == 0) { waitKey = k; play(Audio.MENU); } } }; }
                it[NACT] = item("DE FÁBRICA", new Runnable() { public void run() { System.arraycopy(DEF_KEYS, 0, keyOf, 0, NACT); save(); toast = "TECLAS DE FÁBRICA"; toastT = 90; } });
                it[NACT + 1] = item("LISTO", new Runnable() { public void run() { go(TITLE); } });
                return it; }
            default: return new Item[0];
        }
    }
    interface Val { String get(); void set(int d); }
    Item cycle(final String t, final Val v) { return new Item() { public String text() { return t + ": < " + v.get() + " >"; } public void act(int d) { v.set(d == 0 ? 1 : d); play(Audio.MENU); } }; }

    void nav(int press) {
        if (waitKey >= 0) return;
        if (screen == ARMS) { navArms(press); return; }
        if (screen == HELP) { if ((press & (Input.A | Input.B)) != 0) go(TITLE); return; }
        Item[] it = menu(); if (it.length == 0) return;
        if ((press & Input.UP) != 0) { cur = Math.floorMod(cur - 1, it.length); play(Audio.MENU); }
        if ((press & Input.DOWN) != 0) { cur = Math.floorMod(cur + 1, it.length); play(Audio.MENU); }
        cur = clamp(cur, 0, it.length - 1);
        if ((press & Input.LEFT) != 0) it[cur].act(-1);
        if ((press & Input.RIGHT) != 0) it[cur].act(1);
        if ((press & Input.A) != 0) { play(Audio.MENU); it[cur].act(0); }
        if ((press & Input.B) != 0) back();
    }
    void navArms(int press) {
        int n = Wpn.ALL.length;
        if ((press & Input.UP) != 0) { cur = Math.floorMod(cur - 1, n); play(Audio.MENU); }
        if ((press & Input.DOWN) != 0) { cur = Math.floorMod(cur + 1, n); play(Audio.MENU); }
        if ((press & Input.LEFT) != 0) { armSlot = Math.floorMod(armSlot - 1, SLOTS); cur = slots[armSlot]; play(Audio.MENU); }
        if ((press & Input.RIGHT) != 0) { armSlot = Math.floorMod(armSlot + 1, SLOTS); cur = slots[armSlot]; play(Audio.MENU); }
        if ((press & Input.A) != 0) pickArm(cur);
        if ((press & Input.B) != 0) back();
    }
    void pickArm(int i) {
        if (Wpn.ALL[i].off) { toast = "ESA ARMA ESTÁ APAGADA"; toastT = 80; return; }
        slots[armSlot] = i; save(); play(Audio.PICK); toast = Wpn.ALL[i].label + " EN EL LUGAR " + (armSlot + 1); toastT = 70;
    }

    // ---------- Toques (solo para los menús)
    public void tap(float px, float py) {
        float x = px / s, y = py / s;
        for (int i = hit.size() - 1; i >= 0; i--) { float[] b = hit.get(i); if (x >= b[0] && x < b[0] + b[2] && y >= b[1] && y < b[1] + b[3]) { hitDo.get(i).run(); return; } }
        if (screen == PLAY) { screen = PAUSED; cur = 0; } // tocar el juego lo pausa
    }
    void btn(float x, float y, float w, float h, Runnable r) { hit.add(new float[]{x, y, w, h}); hitDo.add(r); }

    // ---------- Dibujo
    public void draw(Gfx g) {
        s = Math.max(1, g.w() / 240); W = (g.w() + s - 1) / s; H = (g.h() + s - 1) / s; hit.clear(); hitDo.clear();
        g.clear(DEEP);
        g.beginPixels((int) W, (int) H);
        boolean game = screen == PLAY || screen == PAUSED || screen == OVER;
        if (game) drawGame(g); else g.clear(DEEP);
        switch (screen) {
            case TITLE: title(g); break;
            case PAUSED: dim(g); header(g, "PAUSA", H * .3f); list(g, menu(), H * .3f + 20); break;
            case OVER: dim(g); over(g); break;
            case ARMS: arms(g); break;
            case SETUP: header(g, "PARTIDA Y PERSONAJE", 26); list(g, menu(), 48); suitPreview(g); break;
            case KEYS: keys(g); break;
            case HELP: help(g); break;
            default:
        }
        if (toastT > 0 && toast.length() > 0) { float tw = Math.min(W - 8, PixelFont.width(toast, 8) + 10); g.rect(W / 2 - tw / 2, H - 30, tw, 13, NAVY); g.rect(W / 2 - tw / 2, H - 30, tw, 1, GOLD); txt(g, fit(toast, (int) ((W - 14) / 6)), W / 2, H - 20, CREAM, 0); }
        g.endPixels(0, 0, s);
    }
    static String fit(String t, int n) { return t.length() <= n ? t : t.substring(0, Math.max(1, n - 1)) + "."; }
    void txt(Gfx g, String t, float x, float y, int c, int align) { PixelFont.draw(g, t, x, y, 8, c, align, 0xFF000000); }
    void dim(Gfx g) { g.rect(0, 0, W, H, 0xAA000000); }
    void header(Gfx g, String t, float y) { txt(g, t, W / 2, y, GOLD, 0); g.rect(W / 2 - PixelFont.width(t, 8) / 2, y + 3, PixelFont.width(t, 8), 1, GOLD); }
    void list(Gfx g, Item[] it, float y0) {
        float rh = 15;
        for (int i = 0; i < it.length; i++) {
            float y = y0 + i * rh; boolean on = i == cur; final int k = i; final Item x = it[i];
            if (on) { g.rect(10, y - 1, W - 20, rh - 2, BLUE); g.rect(10, y - 1, 2, rh - 2, GOLD); }
            txt(g, fit(x.text(), (int) ((W - 28) / 6)), W / 2, y + 10, on ? GOLD : CREAM, 0);
            btn(0, y - 1, W, rh, new Runnable() { public void run() { if (cur == k) { play(Audio.MENU); x.act(0); } else cur = k; } });
        }
    }
    void title(Gfx g) {
        // fondo: rayas y un robot grande del jugador
        for (int i = 0; i < H; i += 8) g.rect(0, i, W, 4, (i / 8) % 2 == 0 ? 0xFF14183A : DEEP);
        PixelFont.draw(g, "WAP", W / 2, 46, 32, GOLD, 0, 0xFF6E1512);
        txt(g, "LITE", W / 2 + 46, 56, PINK, 0);
        txt(g, "WAR ANDROID PET", W / 2, 70, MUTE, 0);
        RobotArt.COLOR[0] = SUITS[suit];
        g.save(); g.translate(W - 30, 92); g.scale(.9f, .9f); RobotArt.drawPose(g, heroV, (1 << Robot.PIECES) - 1, SUITS[suit], 0); g.restore();
        list(g, menu(), 96);
        txt(g, "TECLAS: " + keyName(keyOf[UP]) + keyName(keyOf[DOWN]) + " ELIGE, " + keyName(keyOf[FIRE]) + " ACEPTA", W / 2, H - 8, MUTE, 0);
    }
    void suitPreview(Gfx g) { RobotArt.COLOR[0] = SUITS[suit]; g.save(); g.translate(W / 2, H - 12); g.scale(1.1f, 1.1f); RobotArt.drawPose(g, heroV, (1 << Robot.PIECES) - 1, SUITS[suit], 0); g.restore(); }
    void keys(Gfx g) {
        header(g, "TECLAS", 22);
        txt(g, waitKey >= 0 ? "APRIETA LA TECLA PARA: " + ACT[waitKey] : "ELIGE UNA ACCIÓN Y APRIETA SU TECLA", W / 2, 38, waitKey >= 0 ? PINK : MUTE, 0);
        list(g, menu(), 50);
        txt(g, "ATRÁS DEL TELÉFONO: VOLVER", W / 2, H - 8, MUTE, 0);
    }
    void help(Gfx g) {
        header(g, "CÓMO SE JUEGA", 22);
        String[] t = {"MUÉVETE CON " + keyName(keyOf[LEFT]) + " " + keyName(keyOf[RIGHT]) + " Y SALTA CON " + keyName(keyOf[JUMP]) + ".",
            "CADA ARMA SE DISPARA CON " + keyName(keyOf[FIRE]) + " MÁS UNA DIRECCIÓN:",
            "  SOLO " + keyName(keyOf[FIRE]) + ": ARMA 4", "  " + keyName(keyOf[LEFT]) + " O " + keyName(keyOf[RIGHT]) + " + " + keyName(keyOf[FIRE]) + ": ARMA 2",
            "  " + keyName(keyOf[UP]) + " + " + keyName(keyOf[FIRE]) + ": ARMA 3", "  " + keyName(keyOf[DOWN]) + " + " + keyName(keyOf[FIRE]) + ": ARMA 1",
            "MANTÉN " + keyName(keyOf[FIRE]) + " EN LAS ARMAS QUE SE CARGAN.", keyName(keyOf[HOOK]) + ": GANCHO. " + keyName(keyOf[PAUSE]) + ": PAUSA.",
            "GANA EL ÚLTIMO QUE QUEDE CON VIDAS.", "", "LAS TECLAS SE CAMBIAN EN EL MENÚ TECLAS."};
        float y = 44; for (String l : t) { y = para(g, l, 8, y, CREAM) + 3; }
        txt(g, keyName(keyOf[FIRE]) + " O ATRÁS: VOLVER", W / 2, H - 8, MUTE, 0);
        btn(0, 0, W, H, new Runnable() { public void run() { go(TITLE); } });
    }
    /** Texto en varias líneas dentro del ancho; devuelve la y de la última línea. */
    float para(Gfx g, String t, float x, float y, int c) {
        int n = (int) ((W - 2 * x) / 6); String rest = t; float yy = y;
        if (rest.isEmpty()) return y + 4;
        while (rest.length() > 0) {
            String line = rest; if (line.length() > n) { int b = line.lastIndexOf(' ', n); if (b <= 0) b = n; line = rest.substring(0, b); rest = rest.substring(b).trim(); } else rest = "";
            yy += 10; txt(g, line, x, yy, c, -1);
        }
        return yy;
    }
    void arms(Gfx g) {
        header(g, "ARMAS", 14);
        float cw = (W - 8) / SLOTS;
        for (int i = 0; i < SLOTS; i++) { // los 4 lugares
            float x = 4 + i * cw; Wpn wp = Wpn.ALL[slots[i]]; boolean on = i == armSlot; final int k = i;
            g.rect(x + 1, 20, cw - 2, 26, on ? GOLD : NAVY); g.rect(x + 2, 21, cw - 4, 24, ELEM[wp.element][0]);
            combo(g, i, x + 4, 28, on ? GOLD : CREAM);
            txt(g, fit(shortName(wp.label), (int) ((cw - 6) / 6)), x + cw / 2, 42, wp.element == Wpn.E_ICE || wp.element == Wpn.E_ELEC ? DEEP : CREAM, 0);
            btn(x, 20, cw, 26, new Runnable() { public void run() { armSlot = k; cur = slots[k]; } });
        }
        int n = Wpn.ALL.length; float rh = 12, top = 52; int rows = (int) ((H - top - 46) / rh);
        if (cur < scroll) scroll = cur; if (cur >= scroll + rows) scroll = cur - rows + 1; scroll = clamp(scroll, 0, Math.max(0, n - rows));
        for (int r = 0; r < rows && scroll + r < n; r++) {
            final int i = scroll + r; Wpn wp = Wpn.ALL[i]; float y = top + r * rh; boolean on = i == cur;
            if (on) g.rect(4, y, W - 8, rh - 1, BLUE);
            g.rect(8, y + 2, 7, 7, ELEM[wp.element][0]); g.rect(8, y + 2, 7, 1, ELEM[wp.element][1]);
            int inUse = -1; for (int k = 0; k < SLOTS; k++) if (slots[k] == i) inUse = k;
            txt(g, fit(wp.label, 28), 20, y + 9, wp.off ? MUTE : on ? GOLD : CREAM, -1);
            if (inUse >= 0) txt(g, "" + (inUse + 1), W - 10, y + 9, MINT, 1);
            btn(0, y, W, rh, new Runnable() { public void run() { if (cur == i) pickArm(i); else cur = i; } });
        }
        if (n > rows) { float k = rows / (float) n, y = top + (H - top - 46) * scroll / (float) n; g.rect(W - 3, y, 2, Math.max(4, (H - top - 46) * k), MUTE); }
        Wpn sel = Wpn.ALL[cur]; g.rect(0, H - 44, W, 44, NAVY); g.rect(0, H - 44, W, 1, ELEM[sel.element][0]);
        txt(g, Wpn.ELEMENTS[sel.element], W - 4, H - 34, ELEM[sel.element][1], 1);
        txt(g, fit(sel.label, 26), 4, H - 34, GOLD, -1);
        para(g, fit(sel.desc, 110), 4, H - 33, CREAM);
    }
    static String shortName(String nm) { return nm.length() > 7 && nm.indexOf(' ') > 0 ? nm.charAt(0) + "." + nm.substring(nm.indexOf(' ') + 1) : nm; }
    /** Dibujito de la combinación de cada lugar: ↓A, ↔A, ↑A o solo A. */
    void combo(Gfx g, int slot, float x, float cy, int c) {
        float q = 3;
        if (slot == 2) g.poly(new float[]{x + q, cy - q, x + 2 * q, cy + q * .7f, x, cy + q * .7f}, c, 0, 0);
        if (slot == 0) g.poly(new float[]{x + q, cy + q, x + 2 * q, cy - q * .7f, x, cy - q * .7f}, c, 0, 0);
        if (slot == 1) { g.poly(new float[]{x, cy, x + q, cy - q, x + q, cy + q}, c, 0, 0); g.poly(new float[]{x + 2.8f * q, cy, x + 1.8f * q, cy - q, x + 1.8f * q, cy + q}, c, 0, 0); }
        PixelFont.draw(g, "A", slot == 3 ? x : x + (slot == 1 ? 3.6f : 2.6f) * q, cy + 3.5f, 8, c, -1, 0);
    }

    // ---------- Juego
    static final int HUD = 24, CARDS = 34;
    void drawGame(Gfx g) {
        int gw = (int) W / 2, gh = (int) (H - HUD - CARDS) / 2;
        g.beginPixels(gw, gh); ren.drawWorld(new Sized(g, gw, gh), w, 0); g.endPixels(0, HUD, 2); // el mundo a la mitad, ampliado: pixel art
        g.rect(0, 0, W, HUD, NAVY); g.rect(0, HUD - 1, W, 1, BLUE);
        Robot me = w.robots[0];
        bar(g, 2, 2, W / 2 - 4, me, true);
        if (w.robots.length == 2) bar(g, W / 2 + 2, 2, W / 2 - 4, w.robots[1], false);
        else { float y = 2; for (int i = 1; i < w.robots.length; i++) { mini(g, W / 2 + 2, y, W / 2 - 4, w.robots[i]); y += 7; } }
        float y0 = H - CARDS; g.rect(0, y0, W, CARDS, NAVY); g.rect(0, y0, W, 1, BLUE);
        float cw = (W - 4) / SLOTS;
        for (int i = 0; i < SLOTS; i++) {
            float x = 2 + i * cw; Wpn wp = me.loadout[i];
            g.rect(x + 1, y0 + 3, cw - 2, CARDS - 5, ELEM[wp.element][0]); g.rect(x + 1, y0 + 3, cw - 2, 1, ELEM[wp.element][1]);
            int tc = wp.element == Wpn.E_ICE || wp.element == Wpn.E_ELEC ? DEEP : CREAM;
            combo(g, i, x + 4, y0 + 11, tc);
            txt(g, fit(shortName(wp.label), (int) ((cw - 6) / 6)), x + cw / 2, y0 + 23, tc, 0);
            float frac = me.reload[i] > 0 ? 1 - me.reload[i] / (float) wp.reload : me.ammo[i] / (float) wp.clip; int c = me.reload[i] > 0 ? MUTE : frac > .5f ? MINT : frac > .2f ? GOLD : RED;
            if (wp.charge > 0 && me.reload[i] == 0) { frac = me.charge[i] / (float) wp.charge; c = SKY; }
            g.rect(x + 3, y0 + CARDS - 7, cw - 6, 2, DEEP); g.rect(x + 3, y0 + CARDS - 7, (cw - 6) * Math.max(0, Math.min(1, frac)), 2, c);
        }
        if (cd > 0 && screen == PLAY) { String t = cd > 30 ? "" + (1 + (cd - 30) / 30) : "¡A LUCHAR!"; PixelFont.draw(g, t, W / 2, HUD + 70, 16, GOLD, 0, 0xFF000000); }
        if (me.pendWpn >= 0 && screen == PLAY) { String t = "ARMA NUEVA: " + Wpn.ALL[me.pendWpn].label; g.rect(0, HUD + 2, W, 12, 0xE0101330); txt(g, fit(t, 39), W / 2, HUD + 11, GOLD, 0); }
    }
    void bar(Gfx g, float x, float y, float wd, Robot r, boolean mine) {
        int col = RobotArt.COLOR[r.id]; int seg = 10, sw = (int) ((wd - 4) / seg), full = (int) Math.ceil(Math.max(0, r.hp) / r.maxHp * seg);
        for (int i = 0; i < seg; i++) g.rect(x + 2 + i * sw, y + 2, sw - 1, 6, i < full ? col : DEEP);
        txt(g, (mine ? "TÚ " : "CPU ") + "x" + Math.max(0, r.lives), x + 2, y + 18, CREAM, -1);
        txt(g, "" + r.kills, x + wd - 2, y + 18, GOLD, 1);
    }
    void mini(Gfx g, float x, float y, float wd, Robot r) {
        int col = RobotArt.COLOR[r.id]; g.rect(x, y, 5, 5, col);
        int seg = 10, sw = (int) ((wd - 30) / seg), full = (int) Math.ceil(Math.max(0, r.hp) / r.maxHp * seg);
        for (int i = 0; i < seg; i++) g.rect(x + 7 + i * sw, y + 1, sw - 1, 3, r.lives < 0 ? DEEP : i < full ? col : DEEP);
        PixelFont.tiny(g, r.lives < 0 ? "OUT" : "x" + r.lives, x + wd, y, CREAM, 1);
    }
    void over(Gfx g) {
        int win = -1; for (Robot r : w.robots) if (r.lives >= 0) win = r.id;
        String t = win == 0 ? "¡GANASTE!" : win > 0 ? "GANÓ " + names[win] : "EMPATE";
        PixelFont.draw(g, t, W / 2, H * .3f, 16, win == 0 ? GOLD : PINK, 0, 0xFF000000);
        Robot me = w.robots[0]; txt(g, "BAJAS: " + me.kills, W / 2, H * .3f + 16, CREAM, 0);
        list(g, menu(), H * .3f + 34);
    }

    long jetSnd;
    void sounds() {
        if (!sound) { for (Fx f : w.fx) if (f.type == Fx.DEATH) { int d = (int) f.a, k = (int) f.b; ren.feed(k == d || k < 0 ? names[d] + " SE BANEÓ DE LA VIDA" : names[d] + " FUE ELIMINADO POR " + names[k], RobotArt.COLOR[d]); } return; }
        for (Fx f : w.fx) switch (f.type) {
            case Fx.EXPLODE: au.play(f.a > 50 ? Audio.BIG : Audio.BOOM); break;
            case Fx.FLASH: { if (f.b < 0) { au.play(Audio.SHOT); break; } String n = Wpn.ALL[(int) f.b].base; if (n.equals("ACUA BLAST")) { long now = System.nanoTime(); if (now - jetSnd > 380_000_000L) { jetSnd = now; au.play(Audio.JET); } break; } au.play(n.endsWith("SHOTGUN") ? Audio.BLAST : Audio.SHOT); break; }
            case Fx.ARMOR: au.play(Audio.ARMOR); break;
            case Fx.BOLT: au.play(Audio.BLAST); break;
            case Fx.WAVE: au.play(Audio.WATER); break;
            case Fx.WHIRL: if (f.a < 2) au.play(Audio.WIND); break;
            case Fx.ZAP: au.play(f.a == 1 ? Audio.BLAST : Audio.ZAP); break;
            case Fx.POWDER: if (f.a == 0) au.play(Audio.PICK); break;
            case Fx.STEAM: if (f.a >= 1) au.play(Audio.WIND); break;
            case Fx.QUAKE: if (f.a == 0) au.play(Audio.BIG); break;
            case Fx.ARC: if (f.a == 2) au.play(Audio.ZAP); else { au.play(Audio.BLAST); au.play(Audio.ZAP); } break;
            case Fx.TELE: if (f.a != 1) au.play(Audio.ZAP); else au.play(Audio.HOOK); break;
            case Fx.SPRING: au.play(f.a == 1 ? Audio.JUMP : Audio.PICK); break;
            case Fx.SNOW: if (f.a == 0) au.play(Audio.BOOM); else if (f.a == 1) au.play(Audio.PICK); break;
            case Fx.HOLE: au.play(f.a == 0 ? Audio.BIG : Audio.BLAST); break;
            case Fx.LAVA: if (f.a == 0) au.play(Audio.WATER); break;
            case Fx.FREEZE: au.play(Audio.PICK); au.play(Audio.BOOM); break;
            case Fx.TESLA: au.play(Audio.ZAP); break;
            case Fx.SAND: au.play(Audio.WIND); break;
            case Fx.GUST: if (f.a != 3 && f.a != 2) au.play(Audio.WIND); break;
            case Fx.SHOCK: au.play(f.a == 0 ? Audio.ZAP : Audio.PICK); break;
            case Fx.MUD: au.play(Audio.PICK); break;
            case Fx.ROCKS: au.play(Audio.BOOM); break;
            case Fx.POISON: au.play(Audio.WATER); break;
            case Fx.CRUMBLE: au.play(Audio.BOOM); break;
            case Fx.ICE: au.play(f.a == 2 ? Audio.BOOM : Audio.PICK); break;
            case Fx.HIT: au.play(Audio.HURT); break;
            case Fx.STOMP: case Fx.SLAM: au.play(Audio.BOOM); break;
            case Fx.GRAB: au.play(Audio.HOOK); break;
            case Fx.JUMP: if (f.a == 0) au.play(Audio.JUMP); break;
            case Fx.HOOK: au.play(Audio.HOOK); break;
            case Fx.PICK: au.play(Audio.PICK); if (f.a == 1 && f.who >= 0 && f.who < names.length) { toast = names[f.who] + " GANA UNA VIDA"; toastT = 120; } if (f.a == 3 && f.who == 0) { toast = "ARMA LISTA: " + w.robots[f.who].loadout[(int) f.b].label; toastT = 100; } break;
            case Fx.DEATH: { au.play(Audio.DEATH); int d = (int) f.a, k = (int) f.b; // aviso arriba de la pantalla
                ren.feed(k == d || k < 0 ? names[d] + " SE BANEÓ DE LA VIDA" : names[d] + " FUE ELIMINADO POR " + names[k], RobotArt.COLOR[d]); break; }
            case Fx.SPLASH: au.play(Audio.JUMP); break;
            case Fx.LASSO: au.play(f.a == 1 ? Audio.HOOK : Audio.JUMP); break;
            case Fx.TRAP: if (f.a != 2) au.play(f.a == 1 ? Audio.BIG : Audio.PICK); break;
            case Fx.FOE: au.play(Audio.SHOT); break;
            case Fx.FOE_DIE: au.play(f.a == BaseRun.BOSS ? Audio.BIG : Audio.BOOM); break;
            case Fx.DOOR: au.play(Audio.HOOK); break;
            case Fx.FIGHT: au.play(Audio.BIG); break;
            case Fx.FALL: au.play(Audio.DEATH); break;
            default:
        }
    }

    // ---------- Nombres de teclas de Android
    public static String keyName(int c) {
        if (c >= 29 && c <= 54) return "" + (char) ('A' + c - 29);
        if (c >= 7 && c <= 16) return "" + (char) ('0' + c - 7);
        switch (c) {
            case 19: return "ARR"; case 20: return "ABA"; case 21: return "IZQ"; case 22: return "DER"; case 23: return "CENTRO";
            case 55: return ","; case 56: return "."; case 57: case 58: return "ALT"; case 59: case 60: return "SHIFT"; case 61: return "TAB"; case 62: return "ESPACIO";
            case 63: return "SYM"; case 66: return "ENTER"; case 67: return "BORRAR"; case 68: return "`"; case 69: return "-"; case 70: return "="; case 71: return "["; case 72: return "]";
            case 74: return ";"; case 75: return "'"; case 76: return "/"; case 77: return "@"; case 81: return "+"; case 82: return "MENÚ"; case 84: return "BUSCAR";
            case 24: return "VOL+"; case 25: return "VOL-"; case 27: return "CÁMARA"; case 80: return "FOCO"; case 5: return "LLAMAR";
            default: return "#" + c;
        }
    }
}
