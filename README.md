# WAP Lite

Versión liviana y vertical de **WAP (War Android Pet)** para teléfonos antiguos con teclado, hecha para el LG Optimus Pro C660 (Android 2.3, pantalla de 240 × 320).

- Batallas contra la máquina (1 a 3 rivales), con todas las armas de WAP.
- Pixel art: el mundo se dibuja a la mitad de resolución y se amplía al doble.
- Teclas configurables (menú TECLAS). De fábrica: WASD para moverse, J dispara, K salta, L gancho, ENTER pausa.
- Sin juego en línea ni actualizaciones automáticas. Mapas más chicos que en WAP para gastar menos memoria.

El motor del juego (`core/`) y el dibujo (`render/Renderer`, `RobotArt`) vienen de WAP; la interfaz vertical es `render/LiteApp.java`.
Pruebas de escritorio: `tools/LiteSim.java` (capturas a 240 × 320 y partidas completas).
