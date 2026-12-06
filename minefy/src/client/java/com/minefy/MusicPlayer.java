package com.minefy;
import net.fabricmc.loader.api.FabricLoader;
import java.io.File;
import java.util.*;
public class MusicPlayer {
  public static final MusicPlayer I = new MusicPlayer();
  public final List<Track> tracks = new ArrayList<>(); public final LinkedList<Integer> recent = new LinkedList<>();
  public final AudioEngine audio = new AudioEngine(); public Config cfg = Config.load();
  public int cur = -1; public boolean playing, shuffle, repeat; public String query = ""; public int tab; // 0 playlist, 1 library, 2 recent
  private final Random rnd = new Random();
  public void scan() {
    tracks.clear(); File dir = FabricLoader.getInstance().getConfigDir().resolve("minefy/music").toFile(); dir.mkdirs();
    File[] fs = dir.listFiles((d, n) -> n.toLowerCase().endsWith(".wav")); if (fs == null) return; Arrays.sort(fs);
    for (File f : fs) try { tracks.add(new Track(f)); } catch (Exception e) { MinefyClient.LOG.warn("Skip {}: {}", f.getName(), e.getMessage()); }
    if (!tracks.isEmpty() && cur < 0) { cur = 0; }
  }
  public Track track() { return cur >= 0 && cur < tracks.size() ? tracks.get(cur) : null; }
  public void select(int i) {
    if (tracks.isEmpty()) return; cur = Math.floorMod(i, tracks.size()); playing = cfg.player;
    recent.remove((Integer) cur); recent.addFirst(cur); while (recent.size() > 8) recent.removeLast();
    audio.play(tracks.get(cur).file, 0, !playing);
  }
  public void toggle() { if (!cfg.player || track() == null) return; if (audio.position() == 0 && !playing && !recent.contains(cur)) { select(cur); return; } playing = !playing; audio.setPaused(!playing); }
  public void next() { select(shuffle && tracks.size() > 1 ? rnd.nextInt(tracks.size()) : cur + 1); }
  public void prev() { if (position() > 4) seek(0); else select(cur - 1); }
  public void seek(double s) { Track t = track(); if (t != null) audio.play(t.file, Math.max(0, Math.min(s, t.duration - 0.5)), !playing); }
  public double position() { return audio.position(); }
  public void tick() {
    if (!cfg.player && playing) { playing = false; audio.setPaused(true); }
    if (playing && audio.isFinished()) { if (repeat) select(cur); else next(); }
  }
  public List<Integer> visible() {
    List<Integer> out = new ArrayList<>(); String q = query.toLowerCase();
    List<Integer> src = new ArrayList<>(); if (tab == 2) src.addAll(recent); else for (int i = 0; i < tracks.size(); i++) src.add(i);
    for (int i : src) { Track t = tracks.get(i); if ((t.title + " " + t.artist).toLowerCase().contains(q)) out.add(i); }
    return out;
  }
}
