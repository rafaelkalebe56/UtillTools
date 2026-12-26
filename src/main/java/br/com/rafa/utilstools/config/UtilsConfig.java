package br.com.rafa.utilstools.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Configuração local. Os campos públicos também facilitam editar o JSON manualmente. */
public final class UtilsConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("utilstools.json");
    public static UtilsConfig INSTANCE = new UtilsConfig();
    /** Current JSON configuration schema version. */
    public Integer configVersion = 9;

    public Armor armor = new Armor();
    public Zoom zoom = new Zoom();
    public Fps fps = new Fps();
    public Brightness brightness = new Brightness();
    public Chat chat = new Chat();
    public Sprint sprint = new Sprint();
    public Fire fire = new Fire();
    public Scoreboard scoreboard = new Scoreboard();
    public Hotbar hotbar = new Hotbar();
    public Coordinates coordinates = new Coordinates();
    public PotionTimers potionTimers = new PotionTimers();
    public MobFocus mobFocus = new MobFocus();

    public static void load() {
        try {
            Files.createDirectories(FILE.getParent());
            if (Files.exists(FILE)) {
                try (Reader reader = Files.newBufferedReader(FILE)) {
                    UtilsConfig loaded = GSON.fromJson(reader, UtilsConfig.class);
                    if (loaded != null) {
                        boolean migrated = false;
                        if (loaded.zoom == null) loaded.zoom = new Zoom();
                        if (loaded.armor == null) loaded.armor = new Armor();
                        if (loaded.chat == null) loaded.chat = new Chat();
                        if (loaded.fire == null) loaded.fire = new Fire();
                        if (loaded.scoreboard == null) loaded.scoreboard = new Scoreboard();
                        if (loaded.fps == null) loaded.fps = new Fps();
                        if (loaded.brightness == null) loaded.brightness = new Brightness();
                        if (loaded.sprint == null) loaded.sprint = new Sprint();
                        if (loaded.hotbar == null) loaded.hotbar = new Hotbar();
                        if (loaded.coordinates == null) loaded.coordinates = new Coordinates();
                        if (loaded.potionTimers == null) {
                            loaded.potionTimers = new PotionTimers();
                            migrated = true;
                        }
                        if (loaded.mobFocus == null) {
                            loaded.mobFocus = new MobFocus();
                            migrated = true;
                        }
                        if (loaded.mobFocus.bossBarEntityIds == null) {
                            loaded.mobFocus.bossBarEntityIds = MobFocus.defaultBossBarEntityIds();
                            migrated = true;
                        }
                        int oldConfigVersion = loaded.configVersion == null ? 0 : loaded.configVersion;
                        if (oldConfigVersion < 3) {
                            // Migra os valores padrão antigos, preservando valores que o usuário personalizou.
                            if (Math.abs(loaded.zoom.sensitivityMultiplier - 0.55D) < 0.000001D) {
                                loaded.zoom.sensitivityMultiplier = 0.20D;
                            }
                            if (loaded.chat.animationDurationMs == 180) {
                                loaded.chat.animationDurationMs = 280;
                            }
                            if (Math.abs(loaded.chat.animationOffsetPx - 8.0F) < 0.0001F) {
                                loaded.chat.animationOffsetPx = 12.0F;
                            }
                            if (Math.abs(loaded.fire.heightScale - 0.42F) < 0.0001F) {
                                loaded.fire.heightScale = 0.72F;
                            }
                            if (Math.abs(loaded.fire.verticalOffset + 0.55F) < 0.0001F) {
                                loaded.fire.verticalOffset = -0.08F;
                            }
                            loaded.configVersion = 3;
                            migrated = true;
                        }
                        if (oldConfigVersion < 4) {
                            // Defaults tuned after in-game feedback; preserve deliberate custom values.
                            if (Math.abs(loaded.zoom.sensitivityMultiplier - 0.20D) < 0.000001D) {
                                loaded.zoom.sensitivityMultiplier = 0.10D;
                            }
                            if (loaded.chat.animationDurationMs == 280) {
                                loaded.chat.animationDurationMs = 400;
                            }
                            if (Math.abs(loaded.chat.animationOffsetPx - 12.0F) < 0.0001F) {
                                loaded.chat.animationOffsetPx = 14.0F;
                            }
                            if (Math.abs(loaded.fire.heightScale - 0.72F) < 0.0001F) {
                                loaded.fire.heightScale = 0.82F;
                            }
                            if (Math.abs(loaded.fire.verticalOffset + 0.08F) < 0.0001F) {
                                loaded.fire.verticalOffset = 0.0F;
                            }
                            loaded.configVersion = 4;
                            migrated = true;
                        }
                        if (oldConfigVersion < 5) {
                            // Coordinates HUD is enabled by default and is toggled with K.
                            loaded.configVersion = 5;
                            migrated = true;
                        }
                        if (oldConfigVersion < 6) {
                            // Potion timer colors and thresholds are introduced in config version 6.
                            loaded.configVersion = 6;
                            migrated = true;
                        }
                        if (oldConfigVersion < 7) {
                            // Mob Focus: target panel and boss-bar entity IDs.
                            loaded.configVersion = 7;
                            migrated = true;
                        }
                        if (oldConfigVersion < 8) {
                            // The Mob Focus heart-to-number threshold was fixed at 300 HP.
                            // The old heartDisplayMaxHealth JSON property is ignored and removed on save.
                            loaded.configVersion = 8;
                            migrated = true;
                        }
                        if (oldConfigVersion < 9) {
                            // 1.0.11 audit: normalize the persisted schema after the 300 HP fixed threshold.
                            // The legacy threshold remains intentionally absent from the config model.
                            loaded.configVersion = 9;
                            migrated = true;
                        }
                        INSTANCE = loaded;
                        if (migrated) save();
                    }
                }
            } else {
                INSTANCE.configVersion = 9;
                save();
            }
        } catch (Exception exception) {
            System.err.println("[UtilsTools] Não foi possível carregar a configuração: " + exception.getMessage());
            INSTANCE = new UtilsConfig();
            INSTANCE.configVersion = 9;
        }
    }

    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            try (Writer writer = Files.newBufferedWriter(FILE)) {
                GSON.toJson(INSTANCE, writer);
            }
        } catch (IOException exception) {
            System.err.println("[UtilsTools] Não foi possível salvar a configuração: " + exception.getMessage());
        }
    }

    public static final class Armor {
        public boolean enabled = true;
        public boolean showOffHand = true;
        public double yellowThreshold = 0.35;
        public double redThreshold = 0.10;
        public int whiteColor = 0xFFFFFFFF;
        public int yellowColor = 0xFFFFD43B;
        public int redColor = 0xFFFF4545;
    }

    public static final class Zoom {
        public boolean enabled = true;
        public double defaultMultiplier = 3.0;
        public double minimumMultiplier = 1.5;
        public double maximumMultiplier = 10.0;
        public double step = 0.5;
        public double sensitivityMultiplier = 0.10;
        public double smoothing = 0.42;
    }

    public static final class Fps {
        public boolean enabled = true;
    }

    public static final class Brightness {
        public boolean enabled = true;
        public boolean startsEnabled = true;
    }

    public static final class Chat {
        public boolean enabled = true;
        public double backgroundOpacity = 0.0;
        public boolean entryAnimation = true;
        public int animationDurationMs = 400;
        public float animationOffsetPx = 14.0F;
    }

    public static final class Sprint {
        public boolean enabled = true;
    }

    public static final class Fire {
        public boolean enabled = true;
        public float heightScale = 0.82F;
        public float verticalOffset = 0.0F;
    }

    public static final class Scoreboard {
        public boolean enabled = true;
    }

    public static final class Hotbar {
        public boolean enabled = true;
        public int durationMs = 125;
    }

    public static final class Coordinates {
        public boolean enabled = true;
    }

    public static final class PotionTimers {
        public boolean enabled = true;
        /** Remaining fraction above this value is white; at or below it becomes yellow. */
        public double yellowThreshold = 0.35;
        /** Remaining fraction below this value becomes red. */
        public double redThreshold = 0.10;
        public int whiteColor = 0xFFFFFFFF;
        public int yellowColor = 0xFFFFD43B;
        public int redColor = 0xFFFF4545;
    }
    public static final class MobFocus {
        public boolean enabled = true;
        /** Entity type identifiers whose vanilla boss bar already communicates health. */
        public List<String> bossBarEntityIds = defaultBossBarEntityIds();

        private static List<String> defaultBossBarEntityIds() {
            List<String> ids = new ArrayList<>();
            ids.add("minecraft:ender_dragon");
            ids.add("minecraft:wither");
            return ids;
        }
    }

}
