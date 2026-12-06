package com.minefy;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
/** Top bar kapsul. Dipakai HUD (collapsed) dan MinefyScreen (saat menu terbuka). */
public final class TopBar {
  public static final int W = 300, H = 24, Y = 6;
  private static int lastLine = -2, prevLine = -2; private static long changed;
  public static int x(int sw) { return (sw - W) / 2; }
  public static boolean hit(int sw, double mx, double my) { int x = x(sw); return mx >= x && mx <= x + W && my >= Y && my <= Y + H; }
  public static void render(DrawContext c, boolean hover, boolean open) {
    MusicPlayer p = MusicPlayer.I; if (!p.cfg.topBar) return;
    MinecraftClient mc = MinecraftClient.getInstance(); TextRenderer tr = mc.textRenderer; int sw = c.getScaledWindowWidth(), x = x(sw), y = Y;
    Glass.glass(c, x, y, W, H, 12, hover ? 1.25f : 1f);
    c.drawText(tr, "MENU", x + 12, y + 8, 0xFFFFFFFF, false);
    c.fill(x + 46, y + 6, x + 47, y + H - 6, 0x55FFFFFF);
    Glass.note(c, x + 53, y + 7, 0xFFFFFFFF); Glass.eq(c, x + 66, y + 6, p.playing && p.cfg.player, 0xFFFFFFFF);
    Track t = p.track(); String text; float a = 1f;
    if (!p.cfg.player) text = "Music off"; else if (t == null) text = "Taruh .wav di config/minefy/music"; else {
      int li = t.lineAt(p.position(), p.cfg.autoSync);
      if (li != lastLine) { prevLine = lastLine; lastLine = li; changed = System.currentTimeMillis(); }
      float k = Math.min(1f, (System.currentTimeMillis() - changed) / (p.cfg.lyricsAnim ? 350f : 1f)); a = k;
      text = li >= 0 ? t.lyrics.get(li).text() : t.title + " · " + t.artist;
    }
    int left = x + 86, right = x + W - 26;
    String shown = tr.trimToWidth(text, right - left);
    c.drawText(tr, shown, left, y + 8 + (int) ((1 - a) * 4), Glass.argb((int) (a * 235), 0xFFFFFF), false);
    int ax = x + W - 18, ay = y + 10;
    for (int i = 0; i < 5; i++) { int dy = open ? Math.abs(i - 2) : 2 - Math.abs(i - 2); c.fill(ax + i, ay + dy, ax + i + 1, ay + dy + 2, 0xFFFFFFFF); }
  }
}
