package com.minefy;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import java.util.List;
/** Menu utama: top bar + panel kaca besar tepat di bawahnya. Koordinat panel lokal 520x150, diskalakan bila layar sempit. */
public class MinefyScreen extends Screen {
  static final int PW = 520, PH = 150; private final MusicPlayer p = MusicPlayer.I; private TextFieldWidget search; private int scroll; private final long opened = System.currentTimeMillis();
  private static final String[] TABS = {"Playlist", "Library", "Recent"}, SET = {"Music Player", "Floating 3D Lyrics", "Top Bar", "Lyrics Animation", "Auto Sync Lyrics"};
  public MinefyScreen() { super(Text.literal("MINEFY")); }
  @Override public boolean shouldPause() { return false; }
  @Override public void renderBackground(DrawContext c, int mx, int my, float d) {}
  float s() { return Math.min(1f, (width - 12f) / PW); }
  int ox() { return Math.round((width - PW * s()) / 2f); } int oy() { return TopBar.Y + TopBar.H + 6; }
  @Override protected void init() {
    search = new TextFieldWidget(textRenderer, Math.round(ox() + 164 * s()), Math.round(oy() + 17 * s()), Math.round(190 * s()), 10, Text.literal("Search"));
    search.setDrawsBackground(false); search.setPlaceholder(Text.literal("Search songs or artists")); search.setEditableColor(0xFFFFFFFF); search.setText(p.query);
    search.setChangedListener(q -> { p.query = q; scroll = 0; }); addDrawableChild(search);
  }
  private void txt(DrawContext c, String t, int x, int y, int rgb, int a) { c.drawText(textRenderer, t, x, y, Glass.argb(a, rgb), false); }
  @Override public void render(DrawContext c, int mx, int my, float delta) {
    float k = MathHelper.clamp((System.currentTimeMillis() - opened) / 420f, 0, 1); k = 1 - (1 - k) * (1 - k) * (1 - k); int ta = (int) (255 * k);
    TopBar.render(c, TopBar.hit(width, mx, my), true);
    float s = s(), pop = .92f + .08f * k; c.getMatrices().pushMatrix(); c.getMatrices().translate(ox() + PW * s / 2f, oy()); c.getMatrices().scale(s * pop, s * pop); c.getMatrices().translate(-PW / 2f, 0);
    double lx = (mx - ox()) / s, ly = (my - oy()) / s; boolean on = p.cfg.player; int ca = on ? ta : (int) (ta * .35);
    Glass.glass(c, 0, 0, PW, PH, 20, k);
    c.fill(148, 14, 149, PH - 14, Glass.argb((int) (50 * k), 0xFFFFFF)); c.fill(368, 14, 369, PH - 14, Glass.argb((int) (50 * k), 0xFFFFFF));
    Track t = p.track();
    // kolom 1: player
    Glass.rrectGradient(c, 12, 12, 52, 52, 8, t != null ? t.c1 : 0xC7CCD4, t != null ? t.c2 : 0x6F7A8C); Glass.rrect(c, 12, 12, 52, 20, 8, Glass.argb((int) (40 * k), 0xFFFFFF));
    txt(c, t != null ? textRenderer.trimToWidth(t.title, 68) : "No track", 72, 18, 0xFFFFFF, ca); txt(c, t != null ? textRenderer.trimToWidth(t.artist, 68) : "", 72, 32, 0xD0D4DA, ca);
    double pos = t != null ? Math.min(p.position(), t.duration) : 0, dur = t != null ? t.duration : 0; float fr = dur > 0 ? (float) (pos / dur) : 0;
    Glass.rrect(c, 12, 76, 128, 3, 1, Glass.argb((int) (70 * k), 0xFFFFFF)); Glass.rrect(c, 12, 76, Math.max(2, (int) (128 * fr)), 3, 1, Glass.argb(ca, 0xFFFFFF));
    txt(c, fmt(pos), 12, 84, 0xD0D4DA, ca); String ds = fmt(dur); txt(c, ds, 140 - textRenderer.getWidth(ds), 84, 0xD0D4DA, ca);
    ctl(c, 22, lx, ly, 10, p.shuffle, ca); ctl(c, 48, lx, ly, 10, false, ca); ctl(c, 76, lx, ly, 13, true, ca); ctl(c, 104, lx, ly, 10, false, ca); ctl(c, 130, lx, ly, 10, p.repeat, ca);
    int ic = Glass.argb(ca, 0xFFFFFF); Glass.shuffle(c, 22, 112, ic); Glass.prev(c, 48, 112, 8, ic); if (p.playing) Glass.pause(c, 76, 112, 10, ic); else Glass.play(c, 77, 112, 10, ic); Glass.next(c, 104, 112, 8, ic); Glass.repeat(c, 130, 112, ic);
    // kolom 2: search, tabs, list
    Glass.rrect(c, 156, 12, 204, 20, 10, Glass.argb((int) (44 * ca / 255f), 0x14181F)); Glass.rrect(c, 160, 19, 6, 6, 3, Glass.argb(ca, 0xFFFFFF)); Glass.rrect(c, 161, 20, 4, 4, 2, Glass.argb((int) (255 * 0), 0));
    for (int i = 0; i < 3; i++) { int x = 156 + i * 69; boolean sel = p.tab == i; if (sel) Glass.rrect(c, x, 37, 66, 14, 7, Glass.argb((int) (70 * ca / 255f), 0xFFFFFF)); else if (inside(lx, ly, x, 37, 66, 14) && on) Glass.rrect(c, x, 37, 66, 14, 7, Glass.argb((int) (28 * ca / 255f), 0xFFFFFF)); txt(c, TABS[i], x + 33 - textRenderer.getWidth(TABS[i]) / 2, 40, sel ? 0xFFFFFF : 0xC8CCD2, ca); }
    List<Integer> vis = p.visible(); scroll = MathHelper.clamp(scroll, 0, Math.max(0, vis.size() - 3));
    if (vis.isEmpty()) txt(c, p.tracks.isEmpty() ? "Taruh .wav di config/minefy/music" : "Tidak ada lagu yang cocok", 160, 70, 0xC8CCD2, ca);
    for (int r = 0; r < 3 && scroll + r < vis.size(); r++) {
      int idx = vis.get(scroll + r), y = 56 + r * 28; Track q = p.tracks.get(idx); boolean cur = idx == p.cur;
      if (cur) Glass.rrect(c, 156, y, 204, 25, 9, Glass.argb((int) (64 * ca / 255f), 0xFFFFFF)); else if (inside(lx, ly, 156, y, 204, 25) && on) Glass.rrect(c, 156, y, 204, 25, 9, Glass.argb((int) (30 * ca / 255f), 0xFFFFFF));
      Glass.rrectGradient(c, 161, y + 3, 19, 19, 5, q.c1, q.c2); txt(c, textRenderer.trimToWidth(q.title, 110), 186, y + 4, 0xFFFFFF, ca); txt(c, textRenderer.trimToWidth(q.artist, 110), 186, y + 14, 0xC0C4CA, ca);
      if (cur) Glass.eq(c, 340, y + 6, p.playing, Glass.argb(ca, 0xFFFFFF)); else { String d = fmt(q.duration); txt(c, d, 354 - textRenderer.getWidth(d), y + 9, 0xC0C4CA, ca); }
    }
    // kolom 3: settings
    txt(c, "Music settings", 378, 16, 0xFFFFFF, ta); boolean[] v = {p.cfg.player, p.cfg.lyrics3d, p.cfg.topBar, p.cfg.lyricsAnim, p.cfg.autoSync};
    for (int i = 0; i < 5; i++) { int y = 32 + i * 21; boolean h = inside(lx, ly, 372, y - 3, 140, 19); if (h) Glass.rrect(c, 372, y - 3, 140, 19, 9, Glass.argb((int) (24 * k), 0xFFFFFF)); txt(c, SET[i], 378, y + 2, 0xFFFFFF, ta); toggle(c, 480, y, v[i], k); }
    txt(c, "Key: M / Esc", 378, 136, 0xA8ACB2, ta);
    c.getMatrices().popMatrix(); super.render(c, mx, my, delta);
  }
  private void ctl(DrawContext c, int cx, double lx, double ly, int r, boolean on, int a) { boolean h = Math.hypot(lx - cx, ly - 112) <= r; if (r == 13) Glass.rrect(c, cx - r, 112 - r, r * 2, r * 2, r, Glass.argb((int) ((h ? 110 : 80) * a / 255f), 0xFFFFFF)); else if (on || h) Glass.rrect(c, cx - r, 112 - r, r * 2, r * 2, r, Glass.argb((int) ((on ? 70 : 34) * a / 255f), 0xFFFFFF)); }
  private void toggle(DrawContext c, int x, int y, boolean on, float k) { Glass.rrect(c, x, y, 26, 13, 6, Glass.argb((int) ((on ? 150 : 55) * k), 0xFFFFFF)); int kx = on ? x + 14 : x + 1; Glass.rrect(c, kx, y + 1, 11, 11, 5, Glass.argb((int) (255 * k), 0xFFFFFF)); }
  private static boolean inside(double x, double y, int bx, int by, int w, int h) { return x >= bx && x < bx + w && y >= by && y < by + h; }
  private static String fmt(double s) { int t = (int) s; return t / 60 + ":" + String.format("%02d", t % 60); }
  @Override public boolean mouseClicked(Click click, boolean doubled) {
    if (super.mouseClicked(click, doubled)) return true; if (click.button() != 0) return false;
    if (TopBar.hit(width, click.x(), click.y())) { close(); return true; }
    double lx = (click.x() - ox()) / s(), ly = (click.y() - oy()) / s(); if (lx < 0 || ly < 0 || lx > PW || ly > PH) return false;
    for (int i = 0; i < 5; i++) if (inside(lx, ly, 372, 29 + i * 21, 140, 19)) { Config g = p.cfg; switch (i) { case 0 -> g.player = !g.player; case 1 -> g.lyrics3d = !g.lyrics3d; case 2 -> g.topBar = !g.topBar; case 3 -> g.lyricsAnim = !g.lyricsAnim; default -> g.autoSync = !g.autoSync; } g.save(); return true; }
    if (!p.cfg.player) return true;
    if (Math.hypot(lx - 76, ly - 112) <= 13) p.toggle(); else if (Math.hypot(lx - 22, ly - 112) <= 10) p.shuffle = !p.shuffle; else if (Math.hypot(lx - 48, ly - 112) <= 10) p.prev(); else if (Math.hypot(lx - 104, ly - 112) <= 10) p.next(); else if (Math.hypot(lx - 130, ly - 112) <= 10) p.repeat = !p.repeat;
    else if (inside(lx, ly, 8, 70, 136, 14) && p.track() != null) p.seek((lx - 12) / 128 * p.track().duration);
    for (int i = 0; i < 3; i++) if (inside(lx, ly, 156 + i * 69, 37, 66, 14)) { p.tab = i; scroll = 0; }
    List<Integer> vis = p.visible(); for (int r = 0; r < 3 && scroll + r < vis.size(); r++) if (inside(lx, ly, 156, 56 + r * 28, 204, 25)) p.select(vis.get(scroll + r));
    return true;
  }
  @Override public boolean mouseScrolled(double mx, double my, double h, double v) { scroll -= (int) Math.signum(v); return true; }
}
