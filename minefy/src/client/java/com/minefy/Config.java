package com.minefy;
import com.google.gson.*;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.*;
public class Config {
  public boolean player = true, lyrics3d = true, topBar = true, lyricsAnim = true, autoSync = true;
  private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("minefy/config.json"); }
  public static Config load() {
    try { return new Gson().fromJson(Files.readString(file()), Config.class); } catch (Exception e) { return new Config(); }
  }
  public void save() {
    try { Files.createDirectories(file().getParent()); Files.writeString(file(), new GsonBuilder().setPrettyPrinting().create().toJson(this)); } catch (Exception ignored) {}
  }
}
