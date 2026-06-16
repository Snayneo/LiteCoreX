package com.fpsboost.client;

import com.fpsboost.FPSBoost;
import com.fpsboost.config.FPSBoostConfig;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.text.Text;
import net.minecraft.text.MutableText;

import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public final class TranslationManager {
    private static final Map<String, String> EN = new HashMap<>();
    private static final Map<String, String> RU = new HashMap<>();
    private static boolean loaded = false;

    private TranslationManager() {}

    private static void load() {
        if (loaded) return;
        loaded = true;
        Gson gson = new Gson();
        Type type = new TypeToken<Map<String, String>>() {}.getType();
        try (InputStreamReader r = new InputStreamReader(TranslationManager.class.getResourceAsStream("/assets/litecorex/lang/en_us.json"), StandardCharsets.UTF_8)) {
            Map<String, String> map = gson.fromJson(r, type);
            if (map != null) EN.putAll(map);
        } catch (Exception e) {
            FPSBoost.LOGGER.warn("Could not load en_us translations", e);
        }

        try (InputStreamReader r = new InputStreamReader(TranslationManager.class.getResourceAsStream("/assets/litecorex/lang/ru_ru.json"), StandardCharsets.UTF_8)) {
            Map<String, String> map = gson.fromJson(r, type);
            if (map != null) RU.putAll(map);
        } catch (Exception e) {
            FPSBoost.LOGGER.warn("Could not load ru_ru translations", e);
        }
    }

    public static MutableText trans(String key, Object... args) {
        load();
        FPSBoostConfig.Language lang = FPSBoost.config().language();
        if (lang == FPSBoostConfig.Language.SYSTEM) {
            return (MutableText) Text.translatable(key, args);
        }

        String template = null;
        if (lang == FPSBoostConfig.Language.EN) template = EN.get(key);
        else if (lang == FPSBoostConfig.Language.RU) template = RU.get(key);

        if (template == null) {
            return Text.translatable(key, args);
        }

        String formatted;
        try {
            if (args == null || args.length == 0) formatted = template;
            else formatted = String.format(template.replace("%s", "%s"), args);
        } catch (Exception e) {
            formatted = template;
        }

        return (MutableText) Text.literal(formatted);
    }
}
