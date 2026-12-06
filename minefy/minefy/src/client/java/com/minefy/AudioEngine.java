package com.minefy;
import javax.sound.sampled.*;
import java.io.File;
/** Pemutar audio di thread terpisah: pause, seek, dan halt yang benar-benar menutup line audio. */
public class AudioEngine {
  private volatile SourceDataLine line; private Thread thread; private volatile boolean paused, finished, failed; private volatile long gen; private double offset; private File file;
  public synchronized void play(File f, double from, boolean startPaused) {
    halt(); file = f; offset = from; paused = startPaused; finished = false; failed = false; final long g = gen;
    thread = new Thread(() -> run(g), "minefy-audio"); thread.setDaemon(true); thread.start();
  }
  private void run(long g) {
    SourceDataLine l = null;
    try (Pcm in = Pcm.open(file, offset)) {
      AudioFormat d = in.format(); l = AudioSystem.getSourceDataLine(d); int fs = d.getFrameSize(), bsz = (int) (d.getSampleRate() * fs / 5); bsz -= bsz % fs; l.open(d, bsz);
      synchronized (this) { if (g != gen) return; line = l; }
      if (!paused) l.start();
      byte[] buf = new byte[4096]; int n;
      while (g == gen && (n = in.read(buf)) > 0) {
        while (paused && g == gen) Thread.sleep(25);
        if (g != gen) break; l.write(buf, 0, n - n % fs);
      }
      if (g == gen) { l.drain(); finished = true; }
    } catch (Exception e) { if (g == gen) { failed = true; MinefyClient.LOG.warn("Gagal memutar {}: {}", file.getName(), e.toString()); } }
    finally { if (l != null) try { l.stop(); l.flush(); l.close(); } catch (Exception ignored) {} }
  }
  public void setPaused(boolean p) { paused = p; SourceDataLine l = line; if (l != null) try { if (p) l.stop(); else l.start(); } catch (Exception ignored) {} }
  public double position() { SourceDataLine l = line; return l == null ? offset : offset + l.getMicrosecondPosition() / 1_000_000.0; }
  public boolean isFinished() { return finished; }
  public boolean hasFailed() { return failed; }
  public synchronized void halt() {
    gen++; SourceDataLine l = line; line = null; if (l != null) try { l.stop(); l.flush(); l.close(); } catch (Exception ignored) {}
    if (thread != null) { thread.interrupt(); thread = null; }
  }
}
