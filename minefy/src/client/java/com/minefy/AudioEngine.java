package com.minefy;
import javax.sound.sampled.*;
import java.io.File;
/** Pemutar WAV via javax.sound. Thread terpisah, mendukung pause dan seek. */
public class AudioEngine {
  private SourceDataLine line; private Thread thread; private volatile boolean paused, stop, finished; private double offset; private File file;
  public synchronized void play(File f, double from, boolean startPaused) {
    halt(); file = f; offset = from; paused = startPaused; stop = false; finished = false;
    thread = new Thread(this::run, "minefy-audio"); thread.setDaemon(true); thread.start();
  }
  private void run() {
    try (AudioInputStream raw = AudioSystem.getAudioInputStream(file)) {
      AudioFormat b = raw.getFormat();
      AudioFormat d = new AudioFormat(AudioFormat.Encoding.PCM_SIGNED, b.getSampleRate(), 16, b.getChannels(), b.getChannels() * 2, b.getSampleRate(), false);
      try (AudioInputStream in = AudioSystem.getAudioInputStream(d, raw)) {
        long skip = (long) (offset * d.getFrameRate()) * d.getFrameSize();
        while (skip > 0) { long s = in.skip(skip); if (s <= 0) break; skip -= s; }
        SourceDataLine l = AudioSystem.getSourceDataLine(d); l.open(d); synchronized (this) { line = l; }
        if (!paused) l.start();
        byte[] buf = new byte[4096]; boolean wasPaused = paused; int n;
        while (!stop && (n = in.read(buf)) > 0) {
          while (paused && !stop) { if (!wasPaused) { l.stop(); wasPaused = true; } Thread.sleep(30); }
          if (wasPaused && !stop) { l.start(); wasPaused = false; }
          l.write(buf, 0, n);
        }
        if (!stop) l.drain();
        l.close(); finished = !stop;
      }
    } catch (Exception e) { finished = true; }
  }
  public void setPaused(boolean p) { paused = p; }
  public synchronized double position() { return line == null ? offset : offset + line.getMicrosecondPosition() / 1_000_000.0; }
  public boolean isFinished() { return finished; }
  public synchronized void halt() { stop = true; paused = false; if (thread != null) { thread.interrupt(); thread = null; } line = null; }
}
