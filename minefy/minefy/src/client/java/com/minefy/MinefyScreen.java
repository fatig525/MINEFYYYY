package com.minefy;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import java.util.List;
/** Menu utama: top bar + panel kaca tepat di bawahnya. Koordinat panel lokal 520x150, diskalakan bila layar sempit. */
public class MinefyScreen extends Screen {
  static final int PW = 520, PH = 150; private final MusicPlayer p = MusicPlayer.I; private TextFieldWidget search; private int scrollT; private boolean closing;
  private static final String[] TABS = {"Playlist", "Library", "Recent"}, SET = {"Music Player", "Floating 3D Lyrics", "Top Bar", "Lyrics Animation", "Auto Sync Lyrics"};
  public MinefyScreen() { super(Text.literal("MINEFY")); Anim.set("scr.open", 0); Anim.set("tab.x", 156 + p.tab * 69); Anim.set("scroll", 0); }
  @Override public boolean shouldPause() { return false; }
  @Override public void renderBackground(DrawContext c, int mx, int my, float d) {}
  @Override public void close() { closing = true; }
  float s() { return Math.min(1f, (width - 12f) / PW); }
  int ox() { return Math.round((width - PW * s()) / 2f); } int oy() { return p.cfg.topBar ? TopBar.Y + TopBar.H + 6 : TopBar.Y; }
  @Override protected void init() {
    search = new TextFieldWidget(textRenderer, Math.round(ox() + 178 * s()), Math.round(oy() + 13 * s()), Math.round(176 * s()), 18, Text.literal("Search"));
    search.setDrawsBackground(false); search.setPlaceholder(Text.literal("Search songs or artists")); search.setEditableColor(0xFFFFFFFF); search.setText(p.query);
    search.setChangedListener(q -> { p.query = q; scrollT = 0; }); addDrawableChild(search);
  }
  private void txt(DrawContext c, String t, int x, int y, int rgb, int a) { if (a > 4) c.drawText(textRenderer, t, x, y, Glass.argb(a, rgb), true); }
  private static boolean in(double x, double y, int bx, int by, int w, int h) { return x >= bx && x < bx + w && y >= by && y < by + h; }
  private static String fmt(double s) { int t = (int) s; return t / 60 + ":" + String.format("%02d", t % 60); }
  private float rowY(int r) { return 56 + (r - Anim.get("scroll")) * 28; }
  @Override public void render(DrawContext c, int mx, int my, float delta) {
    Anim.frame(); float k = Anim.to("scr.open", closing ? 0 : 1, 12); if (closing && k <= 0f) { client.setScreen(null); return; }
    float on = Anim.to("scr.on", p.cfg.player ? 1 : 0, 10); search.visible = k >= .98f && !closing;
    TopBar.render(c, Anim.to("bar.h", TopBar.hit(width, mx, my) ? 1 : 0, 16), k);
    float s = s(), pop = .94f + .06f * k; c.getMatrices().pushMatrix(); c.getMatrices().translate(ox() + PW * s / 2f, oy() + (1 - k) * -10); c.getMatrices().scale(s * pop, s * pop); c.getMatrices().translate(-PW / 2f, 0);
    double lx = (mx - ox()) / s, ly = (my - oy()) / s; int ta = (int) (255 * k), ca = (int) (ta * (.35f + .65f * on)); Track t = p.track();
    Glass.glass(c, 0, 0, PW, PH, 20, k); int dv = Glass.argb((int) (50 * k), 0xFFFFFF); c.fill(148, 14, 149, PH - 14, dv); c.fill(368, 14, 369, PH - 14, dv);
    // kolom 1: player
    float pl = Anim.to("cover", p.playing ? 1 : 0, 7); int in = Math.round((1 - pl) * 3), cs = 52 - in * 2; Glass.rrectGradient(c, 12 + in, 12 + in, cs, cs, 8, t != null ? t.c1 : 0xC7CCD4, t != null ? t.c2 : 0x6F7A8C); Glass.rrect(c, 12 + in, 12 + in, cs, cs / 3, 8, Glass.argb((int) (44 * k), 0xFFFFFF));
    txt(c, t != null ? textRenderer.trimToWidth(t.title, 68) : "No track", 72, 18, 0xFFFFFF, ca); txt(c, t != null ? textRenderer.trimToWidth(t.artist, 68) : "", 72, 32, 0xD6D9DE, ca);
    double pos = t != null ? Math.min(p.position(), t.duration) : 0, dur = t != null ? t.duration : 0; float fr = dur > 0 ? (float) (pos / dur) : 0; if (Math.abs(fr - Anim.get("prog")) > .25f) Anim.set("prog", fr); float pf = Anim.to("prog", fr, 22);
    float ph = Anim.to("prog.h", in(lx, ly, 8, 70, 136, 14) && on > .5f ? 1 : 0, 18); int bh = 3 + Math.round(ph * 2), by = 77 - bh / 2;
    Glass.rrect(c, 12, by, 128, bh, 2, Glass.argb((int) (70 * k), 0xFFFFFF)); Glass.rrect(c, 12, by, Math.max(bh, (int) (128 * pf)), bh, 2, Glass.argb(ca, 0xFFFFFF)); if (ph > .05f) Glass.rrect(c, 12 + (int) (128 * pf) - 3, 74, 6, 6, 3, Glass.argb((int) (ca * ph), 0xFFFFFF));
    txt(c, fmt(pos), 12, 86, 0xD6D9DE, ca); String ds = fmt(dur); txt(c, ds, 140 - textRenderer.getWidth(ds), 86, 0xD6D9DE, ca);
    ctl(c, "sh", 22, lx, ly, 10, p.shuffle, ca); ctl(c, "pv", 48, lx, ly, 10, false, ca); ctl(c, "pp", 76, lx, ly, 13, true, ca); ctl(c, "nx", 104, lx, ly, 10, false, ca); ctl(c, "rp", 130, lx, ly, 10, p.repeat, ca);
    int ic = Glass.argb(ca, 0xFFFFFF); Glass.shuffle(c, 22, 112, ic); Glass.prev(c, 48, 112, 8, ic); if (p.playing) Glass.pause(c, 76, 112, 10, ic); else Glass.play(c, 77, 112, 10, ic); Glass.next(c, 104, 112, 8, ic); Glass.repeat(c, 130, 112, ic);
    // kolom 2: search, tabs, list
    boolean sf = search.isFocused(); float sa = Anim.to("sf", sf ? 1 : 0, 14); Glass.rrect(c, 156, 12, 204, 20, 10, Glass.argb((int) ((46 + 30 * sa) * ca / 255f), 0x10141B)); Glass.magnifier(c, 163, 17, Glass.argb(ca, 0xFFFFFF));
    float tx = Anim.to("tab.x", 156 + p.tab * 69, 16); Glass.rrect(c, Math.round(tx), 37, 66, 14, 7, Glass.argb((int) (72 * ca / 255f), 0xFFFFFF));
    for (int i = 0; i < 3; i++) { int x = 156 + i * 69; float hv = Anim.to("t." + i, in(lx, ly, x, 37, 66, 14) && on > .5f ? 1 : 0, 18); if (p.tab != i && hv > .02f) Glass.rrect(c, x, 37, 66, 14, 7, Glass.argb((int) (30 * hv * ca / 255f), 0xFFFFFF)); txt(c, TABS[i], x + 33 - textRenderer.getWidth(TABS[i]) / 2, 40, p.tab == i ? 0xFFFFFF : 0xD0D3D9, ca); }
    List<Integer> vis = p.visible(); scrollT = MathHelper.clamp(scrollT, 0, Math.max(0, vis.size() - 3)); Anim.to("scroll", scrollT, 14);
    if (vis.isEmpty()) { txt(c, p.tracks.isEmpty() ? "Belum ada lagu" : "Tidak ada lagu yang cocok", 160, 66, 0xFFFFFF, ca); if (p.tracks.isEmpty()) { txt(c, "Taruh .mp3 .mp4 .m4a .wav di", 160, 80, 0xD0D3D9, ca); txt(c, "config/minefy/music", 160, 92, 0xD0D3D9, ca); } }
    for (int r = 0; r < vis.size(); r++) {
      float yf = rowY(r); float fade = Math.min(MathHelper.clamp((yf - 48) / 8f, 0, 1), MathHelper.clamp((148 - (yf + 25)) / 8f, 0, 1)); if (fade <= .02f) continue;
      int idx = vis.get(r), y = Math.round(yf), ra = (int) (ca * fade); Track q = p.tracks.get(idx); boolean cur = idx == p.cur;
      float hv = Anim.to("r." + idx, in(lx, ly, 156, y, 204, 25) && in(lx, ly, 0, 52, PW, 90) && on > .5f ? 1 : 0, 18), cv = Anim.to("rc." + idx, cur ? 1 : 0, 14);
      int bga = (int) ((64 * cv + 32 * hv * (1 - cv)) * ra / 255f); if (bga > 1) Glass.rrect(c, 156, y, 204, 25, 9, Glass.argb(bga, 0xFFFFFF));
      Glass.rrectGradient(c, 161, y + 3, 19, 19, 5, q.c1, q.c2); txt(c, textRenderer.trimToWidth(q.title, 112), 186, y + 4, 0xFFFFFF, ra); txt(c, textRenderer.trimToWidth(q.artist, 112), 186, y + 14, 0xCDD0D6, ra);
      if (cur) Glass.eq(c, 340, y + 6, p.playing, Glass.argb(ra, 0xFFFFFF)); else { String d = fmt(q.duration); txt(c, d, 354 - textRenderer.getWidth(d), y + 9, 0xCDD0D6, ra); }
    }
    // kolom 3: settings
    txt(c, "Music settings", 378, 16, 0xFFFFFF, ta); boolean[] v = {p.cfg.player, p.cfg.lyrics3d, p.cfg.topBar, p.cfg.lyricsAnim, p.cfg.autoSync};
    for (int i = 0; i < 5; i++) { int y = 32 + i * 21; float hv = Anim.to("s." + i, in(lx, ly, 372, y - 3, 140, 19) ? 1 : 0, 18), tg = Anim.to("tg." + i, v[i] ? 1 : 0, 16); if (hv > .02f) Glass.rrect(c, 372, y - 3, 140, 19, 9, Glass.argb((int) (28 * hv * k), 0xFFFFFF)); txt(c, SET[i], 378, y + 2, 0xFFFFFF, ta);
      Glass.rrect(c, 480, y, 26, 13, 6, Glass.argb((int) ((55 + 100 * tg) * k), 0xFFFFFF)); Glass.rrect(c, 481 + Math.round(13 * tg), y + 1, 11, 11, 5, Glass.argb(ta, 0xFFFFFF)); }
    txt(c, "Key: M  |  Esc: tutup", 378, 136, 0xB8BCC2, ta);
    c.getMatrices().popMatrix(); super.render(c, mx, my, delta);
  }
  private void ctl(DrawContext c, String key, int cx, double lx, double ly, int r, boolean tog, int a) {
    float hv = Anim.to("c." + key, Math.hypot(lx - cx, ly - 112) <= r ? 1 : 0, 18), base = r == 13 ? .30f : (tog ? .26f : 0f); int al = (int) ((base + .16f * hv) * a); if (al > 1) Glass.rrect(c, cx - r, 112 - r, r * 2, r * 2, r, Glass.argb(al, 0xFFFFFF));
  }
  @Override public boolean mouseClicked(Click click, boolean doubled) {
    if (closing) return true; if (super.mouseClicked(click, doubled)) return true; if (click.button() != 0) return false;
    if (TopBar.hit(width, click.x(), click.y())) { close(); return true; }
    double lx = (click.x() - ox()) / s(), ly = (click.y() - oy()) / s(); if (lx < 0 || ly < 0 || lx > PW || ly > PH) return false;
    for (int i = 0; i < 5; i++) if (in(lx, ly, 372, 29 + i * 21, 140, 19)) { Config g = p.cfg; switch (i) { case 0 -> g.player = !g.player; case 1 -> g.lyrics3d = !g.lyrics3d; case 2 -> g.topBar = !g.topBar; case 3 -> g.lyricsAnim = !g.lyricsAnim; default -> g.autoSync = !g.autoSync; } g.save(); return true; }
    if (!p.cfg.player) return true;
    if (Math.hypot(lx - 76, ly - 112) <= 13) p.toggle(); else if (Math.hypot(lx - 22, ly - 112) <= 10) p.shuffle = !p.shuffle; else if (Math.hypot(lx - 48, ly - 112) <= 10) p.prev(); else if (Math.hypot(lx - 104, ly - 112) <= 10) p.next(); else if (Math.hypot(lx - 130, ly - 112) <= 10) p.repeat = !p.repeat;
    else if (in(lx, ly, 8, 70, 136, 14) && p.track() != null && p.loaded) p.seek((lx - 12) / 128 * p.track().duration);
    for (int i = 0; i < 3; i++) if (in(lx, ly, 156 + i * 69, 37, 66, 14)) { p.tab = i; scrollT = 0; }
    List<Integer> vis = p.visible(); if (in(lx, ly, 0, 52, PW, 90)) for (int r = 0; r < vis.size(); r++) if (in(lx, ly, 156, Math.round(rowY(r)), 204, 25)) { p.select(vis.get(r)); break; }
    return true;
  }
  @Override public boolean mouseScrolled(double mx, double my, double h, double v) { scrollT -= (int) Math.signum(v); return true; }
}
