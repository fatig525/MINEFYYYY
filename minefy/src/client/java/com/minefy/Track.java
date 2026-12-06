package com.minefy;
import javax.sound.sampled.*;
import java.io.File;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;
public class Track {
  public record Line(double time, String text) {}
  private static final int[][] PAL = {{0xC7CCD4,0x6F7A8C},{0xF3D9B0,0xC47F4B},{0xE6ECEF,0x8AA0AD},{0x9AA5B2,0x2E3745},{0xD9D9D6,0x7B7B78}};
  public final File file; public final String title, artist; public final double duration; public final List<Line> lyrics; public final int c1, c2;
  public Track(File f) throws Exception {
    file = f;
    String n = f.getName().replaceAll("(?i)\\.wav$", "");
    int i = n.indexOf(" - ");
    artist = i > 0 ? n.substring(0, i).trim() : "Unknown artist"; title = i > 0 ? n.substring(i + 3).trim() : n;
    try (AudioInputStream in = AudioSystem.getAudioInputStream(f)) { duration = in.getFrameLength() / in.getFormat().getFrameRate(); }
    int[] p = PAL[Math.floorMod(n.hashCode(), PAL.length)]; c1 = p[0]; c2 = p[1];
    lyrics = parseLrc(new File(f.getParentFile(), n + ".lrc"));
  }
  static List<Line> parseLrc(File f) {
    List<Line> out = new ArrayList<>();
    try {
      Pattern ts = Pattern.compile("\\[(\\d+):(\\d+(?:\\.\\d+)?)]");
      for (String l : Files.readAllLines(f.toPath())) {
        Matcher m = ts.matcher(l); List<Double> times = new ArrayList<>(); int end = 0;
        while (m.find()) { times.add(Integer.parseInt(m.group(1)) * 60 + Double.parseDouble(m.group(2))); end = m.end(); }
        String text = l.substring(end).trim();
        if (!text.isEmpty()) for (double t : times) out.add(new Line(t, text));
      }
    } catch (Exception ignored) {}
    out.sort(Comparator.comparingDouble(Line::time));
    return out;
  }
  /** Index baris lirik aktif. Sync mati: ganti tiap 5 detik tanpa mengikuti timestamp. */
  public int lineAt(double t, boolean sync) {
    if (lyrics.isEmpty()) return -1;
    if (!sync) return (int) (t / 5) % lyrics.size();
    int idx = -1; for (int i = 0; i < lyrics.size(); i++) if (lyrics.get(i).time() <= t) idx = i; else break;
    return idx;
  }
}
