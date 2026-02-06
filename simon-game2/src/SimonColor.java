import java.awt.Color;

public enum SimonColor {
    GREEN(new Color(0x2ECC71), new Color(0x7DFFB0)),
    RED(new Color(0xE74C3C), new Color(0xFF9A8E)),
    BLUE(new Color(0x3498DB), new Color(0x86C9FF)),
    YELLOW(new Color(0xF1C40F), new Color(0xFFE778));

    private final Color base;
    private final Color flash;

    SimonColor(Color base, Color flash) {
        this.base = base;
        this.flash = flash;
    }

    public Color getBase() {
        return base;
    }

    public Color getFlash() {
        return flash;
    }
}
