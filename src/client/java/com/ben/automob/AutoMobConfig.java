package com.ben.automob;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Settings saved to config/automob.json. */
public class AutoMobConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("automob");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("automob.json");

    boolean autoEat = true;
    private Map<String, Boolean> mobs = new LinkedHashMap<>();

    static AutoMobConfig load() {
        AutoMobConfig config = null;
        if (Files.exists(FILE)) {
            try {
                config = GSON.fromJson(Files.readString(FILE), AutoMobConfig.class);
            } catch (IOException | JsonParseException e) {
                LOGGER.warn("Could not read {}, using defaults", FILE, e);
            }
        }
        if (config == null) config = new AutoMobConfig();
        if (config.mobs == null) config.mobs = new LinkedHashMap<>();
        return config;
    }

    void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(this));
        } catch (IOException e) {
            LOGGER.warn("Could not save {}", FILE, e);
        }
    }

    boolean targets(MobTarget mob) {
        Boolean on = mobs.get(mob.id);
        return on == null ? mob.onByDefault : on;
    }

    boolean targets(String mobId) {
        for (MobTarget mob : MobTarget.values()) {
            if (mob.id.equals(mobId)) return targets(mob);
        }
        return false;
    }

    void setTarget(MobTarget mob, boolean on) {
        mobs.put(mob.id, on);
    }
}
