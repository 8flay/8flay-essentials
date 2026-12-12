package dev.eightflay;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import java.nio.file.*;
import java.util.*;

public class Config {
    public static Config c = new Config();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("8flay-essentials.json");

    public boolean enabled = true, flatLoot = false;
    public Set<String> locked = new HashSet<>(), effects = new HashSet<>();
    public float handScale = 1, handX = 0, handY = 0, handZ = 0, dropScale = 1, totemScale = 1;
    public int accent = 0x8B5CF6;

    public static boolean isLocked(ItemStack s) {
        return c.enabled && !s.isEmpty() && c.locked.contains(id(s));
    }
    public static String id(ItemStack s) { return BuiltInRegistries.ITEM.getKey(s.getItem()).toString(); }

    static void load() {
        try {
            if (Files.exists(FILE)) {
                Config read = new Gson().fromJson(Files.readString(FILE), Config.class);
                if (read != null) c = read;
            }
        } catch (Exception e) { System.err.println("[8flay] config: " + e); }
    }
    public static void save() {
        try { Files.writeString(FILE, new Gson().toJson(c)); }
        catch (Exception e) { System.err.println("[8flay] config: " + e); }
    }
}
