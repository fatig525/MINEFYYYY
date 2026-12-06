package com.minefy;
import net.fabricmc.loader.api.FabricLoader;
import java.io.File;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
public class MusicPlayer {
  public static final MusicPlayer I = new MusicPlayer();
  public final List<Track> tracks = new CopyOnWriteArrayList<>(); public final LinkedList<Integer> recent = new LinkedList<>();
  public final AudioEngine audio = new AudioEngine(); public Config cfg = Config.load();
  public volatile int cur = -1; public volatile boolean playing, loaded, shuffle, repeat; public String query = ""; public int tab;
  private final Random rnd = new Random();
  public void scan() {
    Thread t = new Thread(() -> {
      File dir = FabricLoader.getInstance().getConfigDir().resolve("minefy/music").toFile(); dir.mkdirs();
      File[] fs = dir.listFiles((d, n) -> { String l = n.toLowerCase(); return l.endsWith(".mp3") || l.endsWith(".mp4") || l.endsWith(".m4a") || l.endsWith(".wav"); });
      if (fs == null) return; Arrays.sort(fs);
      for (File f : fs) try { tracks.add(new Track(f)); if (cur < 0) cur = 0; } catch (Throwable e) { MinefyClient.LOG.warn("Lewati {}: {}", f.getName(), e.toString()); }
    }, "minefy-scan");
    t.setDaemon(true); t.start();
  }
  public Track track() { int c = cur; return c >= 0 && c < tracks.size() ? tracks.get(c) : null; }
  public void select(int i) {
    if (tracks.isEmpty()) return; cur = Math.floorMod(i, tracks.size()); playing = cfg.player; loaded = true;
    recent.remove((Integer) cur); recent.addFirst(cur); while (recent.size() > 8) recent.removeLast();
    Track t = tracks.get(cur); t.ensureLyrics(); audio.play(t.file, 0, !playing);
  }
  public void stop() { audio.halt(); playing = false; loaded = false; }
  public void toggle() { if (!cfg.player || track() == null) return; if (!loaded) { select(cur); return; } playing = !playing; audio.setPaused(!playing); }
  public void next() { select(shuffle && tracks.size() > 1 ? rnd.nextInt(tracks.size()) : cur + 1); }
  public void prev() { if (position() > 4) seek(0); else select(cur - 1); }
  public void seek(double s) { Track t = track(); if (t != null && loaded) audio.play(t.file, Math.max(0, Math.min(s, t.duration - 0.5)), !playing); }
  public double position() { return loaded ? audio.position() : 0; }
  public void tick() {
    if (!cfg.player && playing) { playing = false; audio.setPaused(true); }
    if (loaded && audio.hasFailed()) { stop(); return; }
    if (loaded && playing && audio.isFinished()) { if (repeat) select(cur); else next(); }
  }
  public List<Integer> visible() {
    List<Integer> out = new ArrayList<>(), src = new ArrayList<>(); String q = query.toLowerCase(); int n = tracks.size();
    if (tab == 2) { for (int i : recent) if (i < n) src.add(i); } else for (int i = 0; i < n; i++) src.add(i);
    for (int i : src) { Track t = tracks.get(i); if ((t.title + " " + t.artist).toLowerCase().contains(q)) out.add(i); }
    return out;
  }
}
