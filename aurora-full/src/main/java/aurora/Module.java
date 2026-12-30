package aurora;

enum Module {
    FPS("FPS", true, 6, 6), COORDS("Coordinates", true, 6, 27), KEYS("Keystrokes", false, 6, 48),
    CPS("CPS", false, 6, 96), PING("Ping", false, 6, 117), CLOCK("Clock", false, 6, 138),
    ARMOUR("Armour", false, 90, 6), POTIONS("Potion timers", false, 90, 30),
    CROSSHAIR("Crosshair", false), ZOOM("Zoom (hold C)", true), SPRINT("Toggle sprint", false),
    FULLBRIGHT("Fullbright", false), SUNSET("Sunset time", false), NIGHT("Night time", false),
    LOWFIRE("Low fire", false), HITCOLOUR("Hit colour", false), OUTLINE("Block outline", false),
    SHADERS("Shaders", false);

    final String label;
    final boolean hud;
    boolean on;
    int x, y, w = 40, h = 17;

    Module(String label, boolean on) { this.label = label; this.on = on; this.hud = false; }

    Module(String label, boolean on, int x, int y) {
        this.label = label; this.on = on; this.hud = true; this.x = x; this.y = y;
    }
}
