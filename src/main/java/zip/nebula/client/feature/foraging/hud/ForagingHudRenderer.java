package zip.nebula.client.feature.foraging.hud;

import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.graphics.ColorKt;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.HoverEvent.ShowText;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ChatEvents.TabListUpdateEvent;
import zip.nebula.client.feature.foraging.ForagingMacroFeature;
import zip.nebula.client.feature.foraging.ForagingTreeStrategy;
import zip.nebula.client.feature.foraging.LushlilacFeature;
import zip.nebula.client.feature.misc.general.JerryHandlerFeature;
import zip.nebula.client.feature.misc.general.PrimalFearHandlerFeature;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.scoreboard.SkillXpTracker;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.tab.TabListManager;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.ui.hud.layout.HudLayoutRegistry;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;

public final class ForagingHudRenderer {
    public static final long LUSHLILAC_TINT_COLOR = ColorKt.Color(0xFFC77DDBL);
    private static final Regex WHISPERS_TAB_PATTERN = new Regex("(?:Forest|Desert) Whispers: ([\\d,.]+[kKmM]?)");
    private static final String[] NEWLINE_DELIMITERS = new String[]{"\n", "\\n"};
    private static final char[] COMPACT_UNIT_SUFFIXES = new char[]{'k', 'K', 'm', 'M'};
    private static final SkyBlockProfileTracker.Stage[] WHISPER_ISLANDS = new SkyBlockProfileTracker.Stage[]{
        SkyBlockProfileTracker.Stage.GALATEA,
        SkyBlockProfileTracker.Stage.TORRHUS_CANYON
    };

    private ForagingHudRenderer() {
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderForagingSection(
        Composer composer,
        int idx,
        Function0<Float> ratioProvider,
        Function3<ColumnScope, Composer, Integer, Unit> statsContent,
        Function2<Composer, Integer, Unit> updateScopeCallback
    ) {
        Composer restartComposer = composer.startRestartGroup(1672199521);
        if (restartComposer.shouldExecute(idx != 0, idx & 1)) {
            HudLayoutRegistry.INSTANCE.getTimestamp();
            String statusText = resolveForagingStatusText();
            Object cachedAction = restartComposer.rememberedValue();
            if (cachedAction == Composer.Companion.getEmpty()) {
                restartComposer.updateRememberedValue(ratioProvider);
                cachedAction = ratioProvider;
            }
            MacroHudComponents.renderSection(
                "Foraging Macro",
                "stone_axe.png",
                null,
                statusText,
                0L,
                (Function0) cachedAction,
                null,
                0.0F,
                true,
                false,
                statsContent,
                restartComposer,
                100859958,
                6,
                724
            );
        } else {
            restartComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = restartComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(updateScopeCallback);
        }
    }

    private static String resolveForagingStatusText() {
        String fightingPrimal = PrimalFearHandlerFeature.INSTANCE.getFightingPrimal();
        if (fightingPrimal != null) {
            return fightingPrimal;
        }
        String killingJerry = JerryHandlerFeature.INSTANCE.getKillingJerry();
        if (killingJerry != null) {
            return killingJerry;
        }
        ForagingTreeStrategy strategy = ForagingMacroFeature.INSTANCE.getForagingTreeStrategy();
        String strategyStatus = strategy != null ? strategy.getStrategyStatusText() : null;
        return strategyStatus != null ? strategyStatus : ForagingMacroFeature.INSTANCE.getLabel();
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderForagingStatsContent(ColumnScope columnScope, Composer composer, int idx, long totalWhispers) {
        if (!composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            composer.skipToGroupEnd();
            return Unit.INSTANCE;
        }
        ForagingMacroFeature macro = ForagingMacroFeature.INSTANCE;
        MacroHudComponents.renderSection(
            "Trees / HR",
            String.format("%,.0f", macro.getTreesChopped().getDistancePrimary()),
            0L,
            composer,
            6,
            4
        );
        HudStat hotfStat = macro.getHOTFXP().getDistance() > 0.0
            ? MacroHudComponents.resolveText("HOTF XP", macro.getHOTFXP())
            : new HudStat("HOTF XP", "N/A");
        List<HudStat> leftStats = CollectionsKt.listOf(
            new HudStat("Trees Chopped", String.format("%,d", (int) macro.getTreesChopped().getDistance())),
            hotfStat,
            MacroHudComponents.resolveText("Whispers", macro.getWhispers()),
            MacroHudComponents.resolveLevel(SkillXpTracker.CombatOption.Foraging)
        );
        String totalWhispersText = totalWhispers > 0L ? String.format("%,d", totalWhispers) : "N/A";
        HudStat[] rightStats = new HudStat[]{
            MacroHudComponents.createSessionTime(macro.getSessionStats()),
            MacroHudComponents.resolveTarget(),
            new HudStat("Whispers (Total)", totalWhispersText),
            MacroHudComponents.getState(SkillXpTracker.CombatOption.Foraging)
        };
        MacroHudComponents.renderSectionExtra(
            leftStats,
            CollectionsKt.listOfNotNull(rightStats),
            composer,
            HudStat.COMPOSE_STABILITY | (HudStat.COMPOSE_STABILITY << 3)
        );
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderLushlilacSection(
        Composer composer,
        int idx,
        Function0<Float> ratioProvider,
        Function3<ColumnScope, Composer, Integer, Unit> statsContent,
        Function2<Composer, Integer, Unit> updateScopeCallback
    ) {
        Composer restartComposer = composer.startRestartGroup(-1428586199);
        if (restartComposer.shouldExecute(idx != 0, idx & 1)) {
            HudLayoutRegistry.INSTANCE.getTimestamp();
            String statusText = LushlilacFeature.INSTANCE.getLabel();
            Object cachedAction = restartComposer.rememberedValue();
            if (cachedAction == Composer.Companion.getEmpty()) {
                restartComposer.updateRememberedValue(ratioProvider);
                cachedAction = ratioProvider;
            }
            MacroHudComponents.renderSection(
                "Lushlilac Macro",
                "flowering_azalea.png",
                null,
                statusText,
                LUSHLILAC_TINT_COLOR,
                (Function0) cachedAction,
                null,
                0.0F,
                true,
                false,
                statsContent,
                restartComposer,
                100884534,
                6,
                708
            );
        } else {
            restartComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = restartComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(updateScopeCallback);
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderLushlilacStatsContent(ColumnScope columnScope, Composer composer, int idx) {
        if (!composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            composer.skipToGroupEnd();
            return Unit.INSTANCE;
        }
        LushlilacFeature macro = LushlilacFeature.INSTANCE;
        MacroHudComponents.renderSection(
            "Lushlilacs / HR",
            String.format("%,.0f", macro.getLushlilacs().getDistancePrimary()),
            0L,
            composer,
            6,
            4
        );
        List<HudStat> leftStats = CollectionsKt.listOf(
            new HudStat("Lushlilacs", String.format("%,d", (int) macro.getLushlilacs().getDistance())),
            MacroHudComponents.resolveHR("Whispers", macro.getWhispers()),
            MacroHudComponents.rememberUiValuePrimary(macro.getSessionStats(), composer, MacroStatsTracker.COUNT),
            MacroHudComponents.resolveLevel(SkillXpTracker.CombatOption.Foraging)
        );
        List<HudStat> rightStats = CollectionsKt.listOf(
            MacroHudComponents.createSessionTime(macro.getSessionStats()),
            MacroHudComponents.createText("Whispers", macro.getWhispers()),
            MacroHudComponents.resolveTarget(),
            MacroHudComponents.getState(SkillXpTracker.CombatOption.Foraging)
        );
        MacroHudComponents.renderSectionExtra(
            leftStats,
            rightStats,
            composer,
            HudStat.COMPOSE_STABILITY | (HudStat.COMPOSE_STABILITY << 3)
        );
        return Unit.INSTANCE;
    }

    public static boolean isOnWhisperIsland() {
        SkyBlockProfileTracker.Stage stage = SkyBlockProfileTracker.INSTANCE.getEntry();
        return NebulaRuntime.isPayloadAlt(stage, (Object[]) WHISPER_ISLANDS);
    }

    public static long extractTabWhisperTotal(String line) {
        MatchResult match = KotlinStringUtils.regexFind(WHISPERS_TAB_PATTERN, line);
        if (match == null) {
            return 0L;
        }
        return parseCompactCount((String) match.getGroupValues().get(1));
    }

    public static long parseCompactCount(String raw) {
        String normalized = raw.replace(",", "");
        double multiplier = 1.0;
        if (StringsKt.endsWith(normalized, "m", true)) {
            multiplier = 1_000_000.0;
        } else if (StringsKt.endsWith(normalized, "k", true)) {
            multiplier = 1_000.0;
        }
        Double parsed = StringsKt.toDoubleOrNull(StringsKt.trimEnd(normalized, COMPACT_UNIT_SUFFIXES));
        return parsed != null ? (long) (parsed * multiplier) : 0L;
    }

    public static void handleRewardChatEvent(ChatEvent.Receive receive) {
        String plain = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
        if (!plain.contains("rewards gained!")) {
            return;
        }
        MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
        MacroStatsTracker.NamedEntry whisperTracker = resolveActiveWhisperTracker(activeMacro);
        if (whisperTracker == null) {
            return;
        }
        for (Object item : receive.getMessage().getSiblings()) {
            Component sibling = (Component) item;
            HoverEvent hover = sibling.getStyle().getHoverEvent();
            if (hover instanceof ShowText showText) {
                parseHoverRewardLines(showText.value().getString(), activeMacro, whisperTracker);
            }
        }
    }

    private static MacroStatsTracker.NamedEntry resolveActiveWhisperTracker(MacroBase activeMacro) {
        if (Objects.equals(activeMacro, ForagingMacroFeature.INSTANCE) && ForagingMacroFeature.INSTANCE.getSessionStats().isState()) {
            return ForagingMacroFeature.INSTANCE.getWhispers();
        }
        if (Objects.equals(activeMacro, LushlilacFeature.INSTANCE) && LushlilacFeature.INSTANCE.getSessionStats().isState()) {
            return LushlilacFeature.INSTANCE.getWhispers();
        }
        return null;
    }

    private static void parseHoverRewardLines(
        String hoverText,
        MacroBase activeMacro,
        MacroStatsTracker.NamedEntry whisperTracker
    ) {
        for (String line : KotlinStdlib.splitStrings(hoverText, NEWLINE_DELIMITERS, false, 0, 6)) {
            String cleaned = StringsKt.trim(NebulaRuntime.parseTextSecondary(line)).toString();
            int sepIdx = KotlinReflectBridge.StringsKt_lastIndexOf$default(cleaned, " x", 0, false, 6, null);
            if (sepIdx < 0) {
                continue;
            }
            String rewardName = cleaned.substring(0, sepIdx);
            Long amount = StringsKt.toLongOrNull(cleaned.substring(sepIdx + 2).replace(",", ""));
            if (amount == null) {
                continue;
            }
            applyRewardLine(rewardName, amount, activeMacro, whisperTracker);
        }
    }

    private static void applyRewardLine(
        String rewardName,
        long amount,
        MacroBase activeMacro,
        MacroStatsTracker.NamedEntry whisperTracker
    ) {
        switch (rewardName) {
            case "Desert Whispers", "Forest Whispers" -> whisperTracker.applyDistance((double) amount);
            case "HOTF Experience" -> {
                if (Objects.equals(activeMacro, ForagingMacroFeature.INSTANCE)) {
                    ForagingMacroFeature.INSTANCE.getHOTFXP().applyDistance((double) amount);
                }
            }
            default -> {
            }
        }
    }

    public static long scanInitialTabWhispers() {
        long latest = 0L;
        for (Object item : TabListManager.INSTANCE.getStrippedLines()) {
            long parsed = extractTabWhisperTotal((String) item);
            if (parsed > 0L) {
                latest = parsed;
            }
        }
        return latest;
    }

    public static long scanUpdatedTabWhispers(TabListUpdateEvent event) {
        long latest = 0L;
        for (Object item : event.getItems()) {
            Component component = (Component) item;
            long parsed = extractTabWhisperTotal(component.getString());
            if (parsed > 0L) {
                latest = parsed;
            }
        }
        return latest;
    }
}
