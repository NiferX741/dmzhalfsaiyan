package com.niferx.dmzhalfsaiyan;

import com.dragonminez.common.racial.RacialRegistry;
import com.mojang.logging.LogUtils;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLPaths;
import org.slf4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;

/**
 * Installs the half-Saiyan race before Dragon Mine Z reads config/dragonminez/races.
 */
@Mod(DmzHalfSaiyanMod.MOD_ID)
public class DmzHalfSaiyanMod {
    public static final String MOD_ID = "dmzhalfsaiyan";
    public static final String RACE_ID = "halfsaiyan";
    /** Bump when the shipped race JSON changes so an older config is rewritten. */
    public static final String RACE_VERSION = "8";

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String[] RACE_FILES = {
            "character.json",
            "stats.json",
            "forms/ssgrades.json",
            "forms/supersaiyan.json",
            "forms/oozaru.json",
            "forms/falseform.json",
            "forms/godritual.json",
            "forms/superforms.json",
            "forms/androidforms.json",
            "forms/legendaryforms.json"
    };

    public DmzHalfSaiyanMod() {
        if (installRace()) {
            reloadDragonMineZIfAlreadyLoaded();
        }
        RacialRegistry.register(new HalfSaiyanLineage());
    }

    /**
     * @return true when race files were written on this launch
     */
    private static boolean installRace() {
        Path raceDir = FMLPaths.CONFIGDIR.get()
                .resolve("dragonminez")
                .resolve("races")
                .resolve(RACE_ID);
        Path marker = raceDir.resolve("halfsaiyan.addon.version");

        try {
            Files.createDirectories(raceDir.resolve("forms"));
            String installed = Files.exists(marker)
                    ? Files.readString(marker, StandardCharsets.UTF_8).trim()
                    : "";
            boolean complete = RACE_VERSION.equals(installed);
            if (complete) {
                for (String name : RACE_FILES) {
                    if (!Files.exists(raceDir.resolve(name))) {
                        complete = false;
                        break;
                    }
                }
            }
            if (complete) {
                LOGGER.info("Half-Saiyan race already installed ({})", raceDir);
                return false;
            }

            for (String name : RACE_FILES) {
                String resource = "/data/dmzhalfsaiyan/race/" + name;
                try (InputStream in = DmzHalfSaiyanMod.class.getResourceAsStream(resource)) {
                    if (in == null) {
                        throw new IOException("Bundled race resource missing: " + resource);
                    }
                    Path target = raceDir.resolve(name);
                    Files.createDirectories(target.getParent());
                    Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
                }
            }
            Files.writeString(marker, RACE_VERSION, StandardCharsets.UTF_8);
            LOGGER.info("Installed the Half-Saiyan race at {}", raceDir);
            return true;
        } catch (IOException e) {
            LOGGER.error("Failed to install the Half-Saiyan race", e);
            return false;
        }
    }

    /**
     * Dragon Mine Z reads race JSON inside its own constructor. If that already happened,
     * reload so the new race is active on this same launch.
     */
    @SuppressWarnings("unchecked")
    private static void reloadDragonMineZIfAlreadyLoaded() {
        try {
            Class<?> manager = Class.forName("com.dragonminez.common.config.ConfigManager");
            Object loaded = manager.getMethod("getLoadedRaces").invoke(null);
            if (!(loaded instanceof List<?> races) || races.isEmpty()) {
                return;
            }
            for (Object race : races) {
                if (RACE_ID.equalsIgnoreCase(String.valueOf(race))) {
                    return;
                }
            }
            Method reload = manager.getMethod("reload");
            reload.invoke(null);
            LOGGER.info("Reloaded Dragon Mine Z configs so the Half-Saiyan race is active this launch");
        } catch (ClassNotFoundException e) {
            LOGGER.warn("Dragon Mine Z is not loaded; the Half-Saiyan files were written but not activated");
        } catch (ReflectiveOperationException e) {
            LOGGER.error("Could not reload Dragon Mine Z configs after installing the Half-Saiyan race", e);
        }
    }
}
