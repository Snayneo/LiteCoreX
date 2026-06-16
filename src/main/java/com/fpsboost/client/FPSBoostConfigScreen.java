package com.fpsboost.client;

import com.fpsboost.FPSBoost;
import com.fpsboost.config.FeatureConfig;
import com.fpsboost.config.PerformanceProfile;
import com.fpsboost.optimization.client.ClientOptimizationManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import com.fpsboost.config.FPSBoostConfig;
import net.minecraft.text.Text;

public final class FPSBoostConfigScreen extends Screen {
    private final Screen parent;
    // Простая вертикальная раскладка кнопок
    private int nextButtonY;
    private int buttonColumn;

    public FPSBoostConfigScreen(Screen parent) {
        super(Text.translatable("screen.litecorex.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.nextButtonY = 32;
        this.buttonColumn = 0;

        // Добавляем профиль
        addCenteredButton(profileText(FPSBoost.config().profile()), button -> {
            PerformanceProfile next = FPSBoost.config().profile().next();
            FPSBoost.config().setProfile(next);
            button.setMessage(profileText(next));
            FPSBoost.saveConfig();
            ClientOptimizationManager.forceApplyVanillaOptions(client);
            this.clearAndInit();
        });

        // Кнопка Max FPS (циклические значения)
        addCenteredButton(maxFpsText(FPSBoost.config().maxFps()), button -> {
            int[] values = new int[]{0, 30, 60, 120, 144, 240};
            int cur = FPSBoost.config().maxFps();
            int nextIndex = 0;
            for (int i = 0; i < values.length; i++) {
                if (values[i] == cur) {
                    nextIndex = (i + 1) % values.length;
                    break;
                }
            }
            int next = values[nextIndex];
            FPSBoost.config().setMaxFps(next);
            FPSBoost.config().setProfile(PerformanceProfile.CUSTOM);
            button.setMessage(maxFpsText(next));
            FPSBoost.saveConfig();
            ClientOptimizationManager.forceApplyVanillaOptions(client);
            this.clearAndInit();
        });

        // Быстро применить профиль Max FPS
        addCenteredButton(TranslationManager.trans("screen.litecorex.apply_preset"), button -> {
            FPSBoost.config().applyMaxFpsPreset();
            FPSBoost.saveConfig();
            ClientOptimizationManager.forceApplyVanillaOptions(client);
            this.clearAndInit();
        });

        // Добавляем остальные опции
        addFeatureToList("screen.litecorex.chunk", FPSBoost.config().chunkOptimization());
        addFeatureToList("screen.litecorex.entity", FPSBoost.config().entityOptimization());
        addFeatureToList("screen.litecorex.tick", FPSBoost.config().tickOptimization());
        addFeatureToList("screen.litecorex.memory", FPSBoost.config().memoryOptimization());
        addFeatureToList("screen.litecorex.client", FPSBoost.config().clientOptimization());
        addFeatureToList("screen.litecorex.render", FPSBoost.config().renderOptimization());
        addFeatureToList("screen.litecorex.render_hacks", FPSBoost.config().renderHacks());

        // Язык модификатора
        addCenteredButton(languageText(FPSBoost.config().language()), button -> {
            FPSBoostConfig.Language next;
            switch (FPSBoost.config().language()) {
                case SYSTEM -> next = FPSBoostConfig.Language.EN;
                case EN -> next = FPSBoostConfig.Language.RU;
                default -> next = FPSBoostConfig.Language.SYSTEM;
            }
            FPSBoost.config().setLanguage(next);
            FPSBoost.saveConfig();
            this.clearAndInit();
        });

        // Кнопки управления внизу
        addDrawableChild(ButtonWidget.builder(Text.translatable("gui.done"), button -> close())
                .dimensions(width / 2 - 100, height - 32, 200, 20)
                .build());
    }

    private void addFeatureToList(String translationKey, FeatureConfig feature) {
        addCenteredButton(Text.translatable(translationKey)
                .append(": ")
                .append(toggleText(feature))
                .append(" / ")
                .append(levelText(feature)), button -> {
            // Переключаем уровень при клике
            feature.setLevel(feature.level().next());
            FPSBoost.config().setProfile(PerformanceProfile.CUSTOM);
            FPSBoost.saveConfig();
            ClientOptimizationManager.forceApplyVanillaOptions(client);
            this.clearAndInit();
        });
    }

    private void addCenteredButton(Text label, ButtonWidget.PressAction action) {
        int bw = 200;
        int by = nextButtonY;

        // If next button would overflow, move to next column
        int bottomLimit = height - 56; // leave space for Done button
        if (by + 20 > bottomLimit) {
            buttonColumn = Math.min(buttonColumn + 1, 1); // max 2 columns
            nextButtonY = 32;
            by = nextButtonY;
        }

        int bx;
        if (buttonColumn == 0) {
            bx = width / 2 - bw - 6; // left column
        } else {
            bx = width / 2 + 6; // right column
        }

        nextButtonY += 24;
        addDrawableChild(ButtonWidget.builder(label, action).dimensions(bx, by, bw, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 12, 0xFFFFFF);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        FPSBoost.saveConfig();
        client.setScreen(parent);
    }

    private static Text toggleText(FeatureConfig feature) {
        return TranslationManager.trans(feature.enabled() ? "screen.litecorex.enabled" : "screen.litecorex.disabled");
    }

    private static Text levelText(FeatureConfig feature) {
        String lv = feature.level().name();
        return TranslationManager.trans("screen.litecorex.level", lv);
    }

    private static Text profileText(PerformanceProfile profile) {
        return TranslationManager.trans("screen.litecorex.profile_value", TranslationManager.trans("screen.litecorex.profile." + profile.name().toLowerCase()).getString());
    }

    private static Text maxFpsText(int value) {
        if (value <= 0) {
            return TranslationManager.trans("screen.litecorex.max_fps_value", TranslationManager.trans("screen.litecorex.max_fps_unlimited").getString());
        }
        return TranslationManager.trans("screen.litecorex.max_fps_value", Integer.toString(value)).append(Text.literal(" ")).append(TranslationManager.trans("screen.litecorex.max_fps"));
    }

    private static Text languageText(FPSBoostConfig.Language language) {
        switch (language) {
            case EN -> {
                return TranslationManager.trans("screen.litecorex.language.en", "English");
            }
            case RU -> {
                return TranslationManager.trans("screen.litecorex.language.ru", "Русский");
            }
            default -> {
                return TranslationManager.trans("screen.litecorex.language.system", "System");
            }
        }
    }
}
