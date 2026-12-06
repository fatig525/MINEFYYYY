package com.minefy;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
/** Top bar kapsul Liquid Glass. Dipakai HUD (collapsed) dan MinefyScreen (saat menu terbuka). */
public final class TopBar {
  public static final int W = 300, H = 26, Y = 6;
  private static String cur = "", prev = ""; private static long changed;
  public static int x(int sw) { return (sw - W) / 2; }
  public static boolean hit(int sw, double mx, double my) { int x = x(sw); return mx >= x && mx <= x + W && my >= Y && my <= Y + H; }
  private static String wanted(MusicPlayer p) {
    Track t = p.track(); if (!p.cfg.player) return "Music off"; if (t == null) return "Taruh lagu di config/minefy/music";
    int li = t.lineAt(p.position(), p.cfg.autoSync); if (li >= 0 && p.loaded) return t.lineText(li);
    if (t.status.equals("searching")) return "Mencari lirik...";
    return t.title + " - " + t.artist;
  }
  private static void text(DrawContext c, TextRenderer tr, String s, int x, int y, int w, int a) { if (a > 4 && !s.isEmpty()) c.drawText(tr, tr.trimToWidth(s, w), x, y, Glass.argb(a, 0xFFFFFF), true); }
  public static void render(DrawContext c, float hover, float open) {
    MusicPlayer p = MusicPlayer.I; Anim.frame(); float vis = Anim.to("bar.vis", p.cfg.topBar ? 1 : 0, 12); if (vis < .01f) return;
    TextRenderer tr = MinecraftClient.getInstance().textRenderer; int sw = c.getScaledWindowWidth(), x = x(sw), y = Y, ta = (int) (255 * vis);
    String want = wanted(p); if (!want.equals(cur)) { prev = cur; cur = want; changed = System.currentTimeMillis(); }
    float k = p.cfg.lyricsAnim ? Anim.ease((System.currentTimeMillis() - changed) / 340f) : 1f;
    c.getMatrices().pushMatrix(); float sc = 1 + .03f * hover, cx = x + W / 2f, cy = y + H / 2f;
    c.getMatrices().translate(cx, cy + (1 - vis) * -8); c.getMatrices().scale(sc, sc); c.getMatrices().translate(-cx, -cy);
    Glass.glass(c, x, y, W, H, 13, vis * (1 + .2f * hover));
    text(c, tr, "MENU", x + 12, y + 9, 40, ta); c.fill(x + 46, y + 6, x + 47, y + H - 6, Glass.argb((int) (90 * vis), 0xFFFFFF));
    Glass.rrect(c, x + 51, y + 4, 18, 18, 9, Glass.argb((int) (64 * vis), 0xFFFFFF)); Glass.note(c, x + 55, y + 6, Glass.argb(ta, 0xFFFFFF));
    Glass.eq(c, x + 75, y + 7, p.playing && p.cfg.player, Glass.argb(ta, 0xFFFFFF));
    int left = x + 94, w = W - 94 - 30;
    if (k < 1f) text(c, tr, prev, left, y + 9 - (int) (4 * k), w, (int) (ta * (1 - k)));
    text(c, tr, cur, left, y + 9 + (int) (4 * (1 - k)), w, (int) (ta * k));
    int ax = x + W - 20, ay = y + 11; for (int i = 0; i < 5; i++) { int d = Math.abs(i - 2); int dy = Math.round((2 - d) * (1 - open) + d * open); c.fill(ax + i, ay + dy, ax + i + 1, ay + dy + 2, Glass.argb(ta, 0xFFFFFF)); }
    c.getMatrices().popMatrix();
  }
}
